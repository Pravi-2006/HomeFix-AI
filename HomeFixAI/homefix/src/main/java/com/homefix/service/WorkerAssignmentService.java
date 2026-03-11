package com.homefix.service;

import com.homefix.model.ServiceType;
import com.homefix.model.Worker;
import com.homefix.repository.WorkerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.Optional;

/**
 * AI Worker Assignment Service
 * Assigns the BEST worker based on:
 * 1. Availability
 * 2. Specialization match
 * 3. Location area (if specified)
 * 4. AI Score = (Rating × 0.4) + (Experience × 0.3) + (Jobs Done × 0.3)
 */
@Service
public class WorkerAssignmentService {

    @Autowired
    private WorkerRepository workerRepository;

    public Optional<Worker> assignBestWorker(ServiceType serviceType, String locationArea) {
        List<Worker> candidates;

        // Try location-specific first
        if (locationArea != null && !locationArea.isEmpty()) {
            candidates = workerRepository.findAvailableWorkersByArea(serviceType, locationArea);
        } else {
            candidates = workerRepository.findBestAvailableWorkers(serviceType);
        }

        // If no location match, try all available workers of the type
        if (candidates.isEmpty()) {
            candidates = workerRepository.findBestAvailableWorkers(serviceType);
        }

        if (candidates.isEmpty()) {
            return Optional.empty();
        }

        // Select best by AI score
        return candidates.stream()
                .max(Comparator.comparingDouble(Worker::getAiScore));
    }

    public void markWorkerUnavailable(Long workerId) {
        workerRepository.findById(workerId).ifPresent(worker -> {
            worker.setIsAvailable(false);
            workerRepository.save(worker);
        });
    }

    public void markWorkerAvailable(Long workerId) {
        workerRepository.findById(workerId).ifPresent(worker -> {
            worker.setIsAvailable(true);
            workerRepository.save(worker);
        });
    }

    public void updateWorkerStats(Long workerId, int newRating) {
        workerRepository.findById(workerId).ifPresent(worker -> {
            // Update rating using rolling average
            int totalJobs = worker.getTotalJobs() + 1;
            double currentRating = worker.getRating() != null ? worker.getRating() : 5.0;
            double newAvgRating = ((currentRating * worker.getTotalJobs()) + newRating) / totalJobs;

            worker.setTotalJobs(totalJobs);
            worker.setRating(Math.round(newAvgRating * 10.0) / 10.0);
            worker.setIsAvailable(true);
            workerRepository.save(worker);
        });
    }
}
