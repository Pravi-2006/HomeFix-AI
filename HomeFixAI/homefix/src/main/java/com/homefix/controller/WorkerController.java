package com.homefix.controller;

import com.homefix.model.ServiceType;
import com.homefix.model.Worker;
import com.homefix.repository.WorkerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/workers")
@CrossOrigin(origins = "*")
public class WorkerController {

    @Autowired
    private WorkerRepository workerRepository;

    // GET /api/workers - All workers
    @GetMapping
    public ResponseEntity<List<Worker>> getAllWorkers() {
        return ResponseEntity.ok(workerRepository.findAll());
    }

    // GET /api/workers/{id}
    @GetMapping("/{id}")
    public ResponseEntity<Worker> getWorker(@PathVariable Long id) {
        return workerRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // GET /api/workers/service/PLUMBER
    @GetMapping("/service/{serviceType}")
    public ResponseEntity<List<Worker>> getByService(@PathVariable ServiceType serviceType) {
        return ResponseEntity.ok(workerRepository.findBestAvailableWorkers(serviceType));
    }

    // POST /api/workers - Register a worker
    @PostMapping
    public ResponseEntity<?> registerWorker(@RequestBody Worker worker) {
        if (workerRepository.existsByEmail(worker.getEmail())) {
            return ResponseEntity.badRequest().body(Map.of("error", "Email already registered"));
        }
        return ResponseEntity.ok(workerRepository.save(worker));
    }

    // PUT /api/workers/{id}/availability
    @PutMapping("/{id}/availability")
    public ResponseEntity<Worker> toggleAvailability(@PathVariable Long id, @RequestBody Map<String, Boolean> body) {
        return workerRepository.findById(id).map(w -> {
            w.setIsAvailable(body.get("available"));
            return ResponseEntity.ok(workerRepository.save(w));
        }).orElse(ResponseEntity.notFound().build());
    }
}
