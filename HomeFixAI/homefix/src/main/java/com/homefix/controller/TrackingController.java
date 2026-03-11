package com.homefix.controller;

import com.homefix.model.Tracking.TrackingStatus;
import com.homefix.service.TrackingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/tracking")
@CrossOrigin(origins = "*")
public class TrackingController {

    @Autowired
    private TrackingService trackingService;

    // GET /api/tracking/{bookingId}
    @GetMapping("/{bookingId}")
    public ResponseEntity<?> getTracking(@PathVariable Long bookingId) {
        return ResponseEntity.ok(trackingService.getTrackingSummary(bookingId));
    }

    // PUT /api/tracking/{bookingId}/status - Worker updates their status
    @PutMapping("/{bookingId}/status")
    public ResponseEntity<?> updateStatus(
            @PathVariable Long bookingId,
            @RequestBody Map<String, Object> body) {
        TrackingStatus status = TrackingStatus.valueOf(body.get("status").toString());
        Integer eta = body.containsKey("eta") ? (Integer) body.get("eta") : null;
        return ResponseEntity.ok(trackingService.updateTracking(bookingId, status, eta));
    }

    // PUT /api/tracking/{bookingId}/location - Worker updates GPS location
    @PutMapping("/{bookingId}/location")
    public ResponseEntity<?> updateLocation(
            @PathVariable Long bookingId,
            @RequestBody Map<String, Double> coords) {
        return ResponseEntity.ok(trackingService.updateWorkerLocation(
                bookingId, coords.get("lat"), coords.get("lng")));
    }
}
