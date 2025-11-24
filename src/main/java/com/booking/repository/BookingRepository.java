package com.booking.repository;

import com.booking.model.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByPropertyIdAndStatusNot(String propertyId, Booking.BookingStatus status);

    @Query("select b from Booking b where b.propertyId = ?1 and b.status <> ?2 and not (b.endDate < ?3 or b.startDate > ?4)")
    List<Booking> findOverlapping(String propertyId, Booking.BookingStatus excludedStatus, LocalDate start, LocalDate end);
}
