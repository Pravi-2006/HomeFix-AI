package com.homefix.repository;

import com.homefix.model.ServiceType;
import com.homefix.model.Worker;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface WorkerRepository extends JpaRepository<Worker, Long> {

    List<Worker> findBySpecialization(ServiceType specialization);

    List<Worker> findBySpecializationAndIsAvailable(ServiceType specialization, Boolean isAvailable);

    @Query("SELECT w FROM Worker w WHERE w.specialization = :serviceType AND w.isAvailable = true ORDER BY w.rating DESC, w.experienceYears DESC")
    List<Worker> findBestAvailableWorkers(@Param("serviceType") ServiceType serviceType);

    @Query("SELECT w FROM Worker w WHERE w.specialization = :serviceType AND w.isAvailable = true AND w.locationArea = :area ORDER BY w.rating DESC")
    List<Worker> findAvailableWorkersByArea(@Param("serviceType") ServiceType serviceType, @Param("area") String area);

    boolean existsByEmail(String email);
}
