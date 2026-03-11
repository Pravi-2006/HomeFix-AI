package com.homefix.dto;

import com.homefix.model.Booking.BookingStatus;
import com.homefix.model.ServiceType;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
public class BookingResponse {
    private Long bookingId;
    private String userName;
    private String workerName;
    private String workerPhone;
    private Double workerRating;
    private ServiceType serviceType;
    private String serviceAddress;
    private LocalDate scheduledDate;
    private Double estimatedPrice;
    private BookingStatus status;
    private LocalDateTime createdAt;
    private String message;

    public static BookingResponse success(Long id, String message) {
        BookingResponse r = new BookingResponse();
        r.bookingId = id;
        r.message = message;
        return r;
    }
}
