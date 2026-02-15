package com.dimas.concert_ticketing.repository;

import com.dimas.concert_ticketing.entity.LedgerEntry;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LedgerEntryRepository extends JpaRepository<LedgerEntry, Long> {
}
