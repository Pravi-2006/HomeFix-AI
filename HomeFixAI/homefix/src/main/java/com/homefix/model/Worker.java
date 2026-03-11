package com.homefix.model;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "workers")
@Data
@NoArgsConstructor
public class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "full_name", nullable = false)
    private String fullName;

    @Column(unique = true, nullable = false)
    private String email;

    private String password;

    @Column(name = "phone_number")
    private String phoneNumber;

    @Enumerated(EnumType.STRING)
    @Column(name = "specialization", nullable = false)
    private ServiceType specialization;

    @Column(name = "experience_years")
    private Integer experienceYears;

    @Column(name = "rating")
    private Double rating = 5.0;

    @Column(name = "total_jobs")
    private Integer totalJobs = 0;

    @Column(name = "is_available")
    private Boolean isAvailable = true;

    @Column(name = "location_area")
    private String locationArea;

    @Column(name = "hourly_rate")
    private Double hourlyRate;

    @Column(name = "profile_image")
    private String profileImage;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @OneToMany(mappedBy = "worker", cascade = CascadeType.ALL)
    private List<Booking> bookings;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
    }

    // AI Score for worker assignment (computed field)
    @Transient
    public double getAiScore() {
        double ratingWeight = (rating != null ? rating : 0) * 0.4;
        double expWeight = (experienceYears != null ? Math.min(experienceYears, 10) : 0) * 0.3;
        double jobsWeight = (totalJobs != null ? Math.min(totalJobs, 100) : 0) * 0.01 * 0.3;
        return ratingWeight + expWeight + jobsWeight;
    }
}
