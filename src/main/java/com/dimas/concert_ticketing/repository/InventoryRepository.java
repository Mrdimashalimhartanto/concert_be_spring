package com.dimas.concert_ticketing.repository;

import com.dimas.concert_ticketing.entity.Inventory;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {
    Optional<Inventory> findByTicketCategoryId(Long ticketCategoryId);
}