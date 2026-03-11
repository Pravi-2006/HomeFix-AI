package com.homefix.service;

import com.homefix.model.Tracking;
import com.homefix.model.Tracking.TrackingStatus;
import com.homefix.repository.TrackingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class TrackingService {

    @Autowired
    private TrackingRepository trackingRepository;

    public Tracking getTracking(Long bookingId) {
        return trackingRepository.findByBookingId(bookingId)
                .orElseThrow(() -> new RuntimeException("Tracking info not found for booking: " + bookingId));
    }

    public Tracking updateTracking(Long bookingId, TrackingStatus status, Integer etaMinutes) {
        Tracking tracking = getTracking(bookingId);
        tracking.setCurrentStatus(status);
        tracking.setStatusMessage(status.getMessage());
        if (etaMinutes != null) {
            tracking.setEstimatedArrivalMinutes(etaMinutes);
        }
        return trackingRepository.save(tracking);
    }

    public Tracking updateWorkerLocation(Long bookingId, double lat, double lng) {
        Tracking tracking = getTracking(bookingId);
        tracking.setWorkerLatitude(lat);
        tracking.setWorkerLongitude(lng);
        return trackingRepository.save(tracking);
    }

    // Returns tracking summary map for API response
    public Map<String, Object> getTrackingSummary(Long bookingId) {
        Tracking tracking = getTracking(bookingId);
        return Map.of(
                "bookingId", bookingId,
                "status", tracking.getCurrentStatus(),
                "statusMessage", tracking.getStatusMessage(),
                "estimatedArrivalMinutes", tracking.getEstimatedArrivalMinutes() != null ? tracking.getEstimatedArrivalMinutes() : 0,
                "workerLat", tracking.getWorkerLatitude() != null ? tracking.getWorkerLatitude() : 0.0,
                "workerLng", tracking.getWorkerLongitude() != null ? tracking.getWorkerLongitude() : 0.0,
                "lastUpdated", tracking.getLastUpdated()
        );
    }
}
