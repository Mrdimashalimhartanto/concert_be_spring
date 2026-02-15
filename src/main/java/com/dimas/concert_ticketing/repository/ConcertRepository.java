package com.dimas.concert_ticketing.repository;

import com.dimas.concert_ticketing.entity.Concert;
import com.dimas.concert_ticketing.enums.ConcertStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ConcertRepository extends JpaRepository<Concert, Long> {
    Page<Concert> findByStatus(ConcertStatus status, Pageable pageable);
}
