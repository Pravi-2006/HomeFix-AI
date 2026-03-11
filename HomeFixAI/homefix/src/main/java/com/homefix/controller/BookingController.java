package com.homefix.controller;

import com.homefix.dto.BookingRequest;
import com.homefix.dto.BookingResponse;
import com.homefix.model.Booking;
import com.homefix.model.Booking.BookingStatus;
import com.homefix.service.BookingService;
import com.homefix.service.PricePredictionService;
import com.homefix.model.ServiceType;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bookings")
@CrossOrigin(origins = "*")
public class BookingController {

    @Autowired
    private BookingService bookingService;

    @Autowired
    private PricePredictionService pricePredictionService;

    // ✅ POST /api/bookings - Create a new booking
    @PostMapping
    public ResponseEntity<BookingResponse> createBooking(@Valid @RequestBody BookingRequest request) {
        BookingResponse response = bookingService.createBooking(request);
        return ResponseEntity.ok(response);
    }

    // ✅ GET /api/bookings/{id} - Get booking details
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(bookingService.getBookingById(id));
    }

    // ✅ GET /api/bookings/user/{userId} - Get all bookings for a user
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Booking>> getUserBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(bookingService.getUserBookings(userId));
    }

    // ✅ PUT /api/bookings/{id}/status - Update booking status
    @PutMapping("/{id}/status")
    public ResponseEntity<Booking> updateStatus(
            @PathVariable Long id,
            @RequestBody Map<String, String> body) {
        BookingStatus status = BookingStatus.valueOf(body.get("status").toUpperCase());
        return ResponseEntity.ok(bookingService.updateBookingStatus(id, status));
    }

    // ✅ POST /api/bookings/{id}/rate - Rate a worker after completion
    @PostMapping("/{id}/rate")
    public ResponseEntity<Booking> rateWorker(
            @PathVariable Long id,
            @RequestBody Map<String, Object> body) {
        int rating = (Integer) body.get("rating");
        String feedback = (String) body.getOrDefault("feedback", "");
        return ResponseEntity.ok(bookingService.rateWorker(id, rating, feedback));
    }

    // ✅ GET /api/bookings/estimate?serviceType=PLUMBER - Quick price estimate
    @GetMapping("/estimate")
    public ResponseEntity<Map<String, Object>> getEstimate(@RequestParam ServiceType serviceType) {
        double estimated = pricePredictionService.quickEstimate(serviceType);
        return ResponseEntity.ok(Map.of(
                "serviceType", serviceType,
                "estimatedPrice", estimated,
                "currency", "INR",
                "note", "Final price may vary based on worker & complexity"
        ));
    }
}
