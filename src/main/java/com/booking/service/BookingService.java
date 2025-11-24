package com.booking.service;

import com.booking.model.Block;
import com.booking.model.Booking;
import com.booking.repository.BlockRepository;
import com.booking.repository.BookingRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import com.booking.model.Booking.BookingStatus;

@Service
public class BookingService {
    private final BookingRepository bookingRepo;
    private final BlockRepository blockRepo;

    public BookingService(BookingRepository bookingRepo, BlockRepository blockRepo) {
        this.bookingRepo = bookingRepo;
        this.blockRepo = blockRepo;
    }

    @Transactional
    public Booking createBooking(Booking booking) {
        validateDates(booking.getStartDate(), booking.getEndDate());
        // check overlap with active bookings
        List<Booking> overlappingBookings = bookingRepo.findOverlapping(
                booking.getPropertyId(), BookingStatus.CANCELED, booking.getStartDate(), booking.getEndDate());
        if (!overlappingBookings.isEmpty()) {
            throw new IllegalStateException("Overlap with existing booking");
        }
        // check overlap with blocks
        List<Block> overlappingBlocks = blockRepo.findOverlapping(booking.getPropertyId(),
                booking.getStartDate(), booking.getEndDate());
        if (!overlappingBlocks.isEmpty()) {
            throw new IllegalStateException("Overlap with block");
        }
        booking.setStatus(BookingStatus.ACTIVE);
        return bookingRepo.save(booking);
    }

    @Transactional
    public Booking updateBooking(Long id, Booking update) {
        Booking exist = bookingRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        if (exist.getStatus() == BookingStatus.DELETED) {
            throw new IllegalStateException("Booking deleted");
        }
        validateDates(update.getStartDate(), update.getEndDate());
        // check overlaps excluding this booking id
        List<Booking> overlapping = bookingRepo.findOverlapping(update.getPropertyId(), BookingStatus.CANCELED,
                update.getStartDate(), update.getEndDate());
        boolean conflict = overlapping.stream().anyMatch(b -> !b.getId().equals(id));
        if (conflict) throw new IllegalStateException("Overlap with existing booking");
        List<Block> overlappingBlocks = blockRepo.findOverlapping(update.getPropertyId(), update.getStartDate(), update.getEndDate());
        if (!overlappingBlocks.isEmpty()) throw new IllegalStateException("Overlap with block");
        exist.setStartDate(update.getStartDate());
        exist.setEndDate(update.getEndDate());
        exist.setGuestName(update.getGuestName());
        exist.setGuestEmail(update.getGuestEmail());
        return bookingRepo.save(exist);
    }

    @Transactional
    public Booking cancelBooking(Long id) {
        Booking exist = bookingRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        exist.setStatus(BookingStatus.CANCELED);
        return bookingRepo.save(exist);
    }

    @Transactional
    public Booking rebook(Long id) {
        Booking exist = bookingRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        if (exist.getStatus() != BookingStatus.CANCELED) throw new IllegalStateException("Only canceled can be rebooked");
        // check overlaps again
        List<Booking> overlapping = bookingRepo.findOverlapping(exist.getPropertyId(), BookingStatus.CANCELED,
                exist.getStartDate(), exist.getEndDate());
        if (!overlapping.isEmpty()) throw new IllegalStateException("Overlap with existing booking");
        List<Block> overlappingBlocks = blockRepo.findOverlapping(exist.getPropertyId(), exist.getStartDate(), exist.getEndDate());
        if (!overlappingBlocks.isEmpty()) throw new IllegalStateException("Overlap with block");
        exist.setStatus(BookingStatus.ACTIVE);
        return bookingRepo.save(exist);
    }

    @Transactional
    public void deleteBooking(Long id) {
        Booking exist = bookingRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Booking not found"));
        bookingRepo.delete(exist);
    }

    public Booking getBooking(Long id) {
        return bookingRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Booking not found"));
    }

    // Blocks operations
    @Transactional
    public Block createBlock(Block block) {
        validateDates(block.getStartDate(), block.getEndDate());
        // incompatible with active bookings
        List<Booking> overlapping = bookingRepo.findOverlapping(block.getPropertyId(), BookingStatus.CANCELED,
                block.getStartDate(), block.getEndDate());
        if (!overlapping.isEmpty()) throw new IllegalStateException("Block overlaps with bookings");
        return blockRepo.save(block);
    }

    @Transactional
    public Block updateBlock(Long id, Block update) {
        Block exist = blockRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Block not found"));
        validateDates(update.getStartDate(), update.getEndDate());
        // ensure not overlapping with bookings
        List<Booking> overlapping = bookingRepo.findOverlapping(update.getPropertyId(), BookingStatus.CANCELED,
                update.getStartDate(), update.getEndDate());
        if (!overlapping.isEmpty()) throw new IllegalStateException("Block overlaps with bookings");
        exist.setStartDate(update.getStartDate());
        exist.setEndDate(update.getEndDate());
        exist.setPropertyId(update.getPropertyId());
        return blockRepo.save(exist);
    }

    @Transactional
    public void deleteBlock(Long id) {
        Block exist = blockRepo.findById(id).orElseThrow(() -> new EntityNotFoundException("Block not found"));
        blockRepo.delete(exist);
    }

    private void validateDates(LocalDate start, LocalDate end) {
        if (start == null || end == null) throw new IllegalArgumentException("Dates required");
        if (end.isBefore(start)) throw new IllegalArgumentException("endDate must be >= startDate");
    }

    public void deleteAllBookings() {
        bookingRepo.deleteAll();
    }

    public void deleteAllBlocks() {
        blockRepo.deleteAll();
    }
}
