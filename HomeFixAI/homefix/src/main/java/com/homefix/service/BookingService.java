package com.homefix.service;

import com.homefix.dto.BookingRequest;
import com.homefix.dto.BookingResponse;
import com.homefix.model.*;
import com.homefix.model.Booking.BookingStatus;
import com.homefix.model.Tracking.TrackingStatus;
import com.homefix.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private TrackingRepository trackingRepository;

    @Autowired
    private WorkerAssignmentService assignmentService;

    @Autowired
    private PricePredictionService pricePredictionService;

    public BookingResponse createBooking(BookingRequest request) {
        // 1. Fetch user
        User user = userRepository.findById(request.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found with id: " + request.getUserId()));

        // 2. AI: Assign best worker
        Optional<Worker> workerOpt = assignmentService.assignBestWorker(request.getServiceType(), request.getLocationArea());

        // 3. Create booking
        Booking booking = new Booking();
        booking.setUser(user);
        booking.setServiceType(request.getServiceType());
        booking.setServiceAddress(request.getServiceAddress());
        booking.setDescription(request.getDescription());
        booking.setScheduledDate(request.getScheduledDate());

        Worker assignedWorker = null;
        if (workerOpt.isPresent()) {
            assignedWorker = workerOpt.get();
            booking.setWorker(assignedWorker);
            booking.setStatus(BookingStatus.ASSIGNED);
            assignmentService.markWorkerUnavailable(assignedWorker.getId());
        } else {
            booking.setStatus(BookingStatus.PENDING);
        }

        // 4. AI: Predict price
        double estimatedPrice = pricePredictionService.predictPrice(
                request.getServiceType(),
                assignedWorker,
                request.getDescription(),
                request.getScheduledDate()
        );
        booking.setEstimatedPrice(estimatedPrice);

        Booking saved = bookingRepository.save(booking);

        // 5. Initialize tracking if worker assigned
        if (assignedWorker != null) {
            Tracking tracking = new Tracking();
            tracking.setBooking(saved);
            tracking.setCurrentStatus(TrackingStatus.WORKER_ASSIGNED);
            tracking.setStatusMessage(TrackingStatus.WORKER_ASSIGNED.getMessage());
            tracking.setEstimatedArrivalMinutes(30);
            trackingRepository.save(tracking);
        }

        // 6. Build response
        BookingResponse response = new BookingResponse();
        response.setBookingId(saved.getId());
        response.setUserName(user.getFullName());
        response.setServiceType(request.getServiceType());
        response.setServiceAddress(request.getServiceAddress());
        response.setScheduledDate(request.getScheduledDate());
        response.setEstimatedPrice(estimatedPrice);
        response.setStatus(saved.getStatus());
        response.setCreatedAt(saved.getCreatedAt());

        if (assignedWorker != null) {
            response.setWorkerName(assignedWorker.getFullName());
            response.setWorkerPhone(assignedWorker.getPhoneNumber());
            response.setWorkerRating(assignedWorker.getRating());
            response.setMessage("✅ Booking confirmed! Worker " + assignedWorker.getFullName() + " has been assigned.");
        } else {
            response.setMessage("⏳ Booking created. We are finding the best worker for you!");
        }

        return response;
    }

    public List<Booking> getUserBookings(Long userId) {
        return bookingRepository.findByUserIdOrderByCreatedAtDesc(userId);
    }

    public Booking getBookingById(Long bookingId) {
        return bookingRepository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found: " + bookingId));
    }

    public Booking updateBookingStatus(Long bookingId, BookingStatus status) {
        Booking booking = getBookingById(bookingId);
        booking.setStatus(status);

        if (status == BookingStatus.COMPLETED && booking.getWorker() != null) {
            assignmentService.markWorkerAvailable(booking.getWorker().getId());
        } else if (status == BookingStatus.CANCELLED && booking.getWorker() != null) {
            assignmentService.markWorkerAvailable(booking.getWorker().getId());
        }

        return bookingRepository.save(booking);
    }

    public Booking rateWorker(Long bookingId, int rating, String feedback) {
        Booking booking = getBookingById(bookingId);

        if (booking.getStatus() != BookingStatus.COMPLETED) {
            throw new RuntimeException("Can only rate completed bookings");
        }

        booking.setWorkerRating(rating);
        booking.setFeedback(feedback);

        if (booking.getWorker() != null) {
            assignmentService.updateWorkerStats(booking.getWorker().getId(), rating);
        }

        return bookingRepository.save(booking);
    }
}
