package com.dimas.concert_ticketing.repository;

import com.dimas.concert_ticketing.entity.Booking;
import com.dimas.concert_ticketing.enums.BookingState;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.List;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    List<Booking> findByStateAndExpiresAtBefore(BookingState state, LocalDateTime before);
    List<Booking> findByBuyerEmailOrderByCreatedAtDesc(String buyerEmail);
    List<Booking> findAllByOrderByCreatedAtDesc();
}
