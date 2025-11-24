package com.booking.repository;

import com.booking.model.Block;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDate;
import java.util.List;

public interface BlockRepository extends JpaRepository<Block, Long> {
    @Query("select b from Block b where b.propertyId = ?1 and not (b.endDate < ?2 or b.startDate > ?3)")
    List<Block> findOverlapping(String propertyId, LocalDate start, LocalDate end);
}
