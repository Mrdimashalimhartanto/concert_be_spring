package com.dimas.concert_ticketing.repository;

import com.dimas.concert_ticketing.entity.TicketCategory;
import com.dimas.concert_ticketing.enums.TicketCategoryType;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TicketCategoryRepository extends JpaRepository<TicketCategory, Long> {
    List<TicketCategory> findByConcertId(Long concertId);
    Optional<TicketCategory> findByConcertIdAndType(Long concertId, TicketCategoryType type);
}
