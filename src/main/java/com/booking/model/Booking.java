package com.booking.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDate;

@Entity
@Table(name = "bookings")
@NoArgsConstructor
@AllArgsConstructor
@Data
public class Booking {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private String propertyId;
    private String guestName;
    private String guestEmail;
    private LocalDate startDate;
    private LocalDate endDate;
    private BookingStatus status;
    public enum BookingStatus {
        ACTIVE,
        CANCELED,
        DELETED
    }
}
