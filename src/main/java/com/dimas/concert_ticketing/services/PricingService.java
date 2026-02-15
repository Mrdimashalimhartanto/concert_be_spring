package com.dimas.concert_ticketing.services;

import com.dimas.concert_ticketing.dto.concert.CategoryItem;
import com.dimas.concert_ticketing.dto.concert.PricingResponse;
import com.dimas.concert_ticketing.repository.InventoryRepository;
import com.dimas.concert_ticketing.repository.TicketCategoryRepository;
import org.springframework.stereotype.Service;

import java.util.stream.Collectors;

@Service
public class PricingService {

    private final TicketCategoryRepository categoryRepo;
    private final InventoryRepository inventoryRepo;

    public PricingService(TicketCategoryRepository categoryRepo, InventoryRepository inventoryRepo) {
        this.categoryRepo = categoryRepo;
        this.inventoryRepo = inventoryRepo;
    }

    public PricingResponse getPricing(Long concertId) {
        var categories = categoryRepo.findByConcertId(concertId)
                .stream()
                .map(cat -> {
                    var inv = inventoryRepo.findByTicketCategoryId(cat.getId()).orElse(null);
                    Integer total = inv != null ? inv.getTotalSeats() : null;
                    Integer avail = inv != null ? inv.getAvailableSeats() : null;
                    return new CategoryItem(cat.getId(), cat.getType(), cat.getPrice(), total, avail);
                })
                .collect(Collectors.toList());

        return new PricingResponse(concertId, categories);
    }
}
