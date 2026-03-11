package com.homefix.repository;

import com.homefix.model.Booking;
import com.homefix.model.Booking.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    List<Booking> findByWorkerId(Long workerId);

    List<Booking> findByStatus(BookingStatus status);

    List<Booking> findByUserIdOrderByCreatedAtDesc(Long userId);

    List<Booking> findByWorkerIdAndStatus(Long workerId, BookingStatus status);

    @Query("SELECT COUNT(b) FROM Booking b WHERE b.worker.id = :workerId AND b.status = 'COMPLETED'")
    Long countCompletedJobsByWorker(Long workerId);
}
