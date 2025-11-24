package com.booking.controller;

import com.booking.model.Block;
import com.booking.model.Booking;
import com.booking.service.BookingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class BookingController {
    private final BookingService svc;

    public BookingController(BookingService svc) {
        this.svc = svc;
    }

    // Bookings
    @PostMapping("/bookings")
    public ResponseEntity<?> createBooking(@RequestBody Booking booking) {
        try {
        return ResponseEntity.status(201).body(svc.createBooking(booking));
    } catch (IllegalStateException ex) {
        if (ex.getMessage().contains("Overlap")) {
            return ResponseEntity.status(409)
                    .body(Map.of("message", ex.getMessage()));
        }
        throw ex;
    }
    }

    @PutMapping("/bookings/{id}")
    public ResponseEntity<?> updateBooking(@PathVariable Long id, @RequestBody Booking b) {
        return ResponseEntity.ok(svc.updateBooking(id, b));
    }

    @PostMapping("/bookings/{id}/cancel")
    public ResponseEntity<?> cancelBooking(@PathVariable Long id) {
        return ResponseEntity.ok(svc.cancelBooking(id));
    }

    @PostMapping("/bookings/{id}/rebook")
    public ResponseEntity<?> rebook(@PathVariable Long id) {
        return ResponseEntity.ok(svc.rebook(id));
    }

    @DeleteMapping("/bookings/{id}")
    public ResponseEntity<?> deleteBooking(@PathVariable Long id) {
        svc.deleteBooking(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/bookings")
    public ResponseEntity<?> deleteAllBookings() {
        svc.deleteAllBookings();
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/bookings/{id}")
    public ResponseEntity<?> getBooking(@PathVariable Long id) {
        return ResponseEntity.ok(svc.getBooking(id));
    }

    // Blocks
    @PostMapping("/blocks")
    public ResponseEntity<?> createBlock(@RequestBody Block block) {
        return ResponseEntity.status(201).body(svc.createBlock(block));
    }

    @PutMapping("/blocks/{id}")
    public ResponseEntity<?> updateBlock(@PathVariable Long id, @RequestBody Block b) {
        return ResponseEntity.ok(svc.updateBlock(id, b));
    }

    @DeleteMapping("/blocks/{id}")
    public ResponseEntity<?> deleteBlock(@PathVariable Long id) {
        svc.deleteBlock(id);
        return ResponseEntity.noContent().build();
    }

    @DeleteMapping("/blocks")
    public ResponseEntity<?> deleteAllBlocks() {
        svc.deleteAllBlocks();
        return ResponseEntity.noContent().build();
    }
}
