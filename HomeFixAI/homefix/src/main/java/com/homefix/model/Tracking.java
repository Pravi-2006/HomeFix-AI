package com.homefix.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Entity
@Table(name = "tracking")
@Data
@NoArgsConstructor
public class Tracking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "booking_id", nullable = false)
    private Booking booking;

    @Column(name = "worker_latitude")
    private Double workerLatitude;

    @Column(name = "worker_longitude")
    private Double workerLongitude;

    @Enumerated(EnumType.STRING)
    @Column(name = "current_status")
    private TrackingStatus currentStatus;

    @Column(name = "estimated_arrival_minutes")
    private Integer estimatedArrivalMinutes;

    @Column(name = "status_message")
    private String statusMessage;

    @Column(name = "last_updated")
    private LocalDateTime lastUpdated;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }

    public enum TrackingStatus {
        WORKER_ASSIGNED("Worker has been assigned"),
        WORKER_HEADING("Worker is heading to your location"),
        WORKER_NEARBY("Worker is nearby"),
        WORKER_ARRIVED("Worker has arrived"),
        WORK_IN_PROGRESS("Work is in progress"),
        WORK_COMPLETED("Work has been completed");

        private final String message;

        TrackingStatus(String message) {
            this.message = message;
        }

        public String getMessage() {
            return message;
        }
    }
}
