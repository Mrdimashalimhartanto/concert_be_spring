package com.dimas.concert_ticketing.services;

import com.dimas.concert_ticketing.dto.concert.*;
import com.dimas.concert_ticketing.entity.Concert;
import com.dimas.concert_ticketing.entity.Inventory;
import com.dimas.concert_ticketing.entity.TicketCategory;
import com.dimas.concert_ticketing.repository.ConcertRepository;
import com.dimas.concert_ticketing.repository.InventoryRepository;
import com.dimas.concert_ticketing.repository.TicketCategoryRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.dimas.concert_ticketing.dto.concert.UpdateConcertRequest;

import java.math.BigDecimal;
import java.util.stream.Collectors;

@Service
public class ConcertService {

    private final ConcertRepository concertRepo;
    private final TicketCategoryRepository categoryRepo;
    private final InventoryRepository inventoryRepo;

    public ConcertService(ConcertRepository concertRepo, TicketCategoryRepository categoryRepo,
            InventoryRepository inventoryRepo) {
        this.concertRepo = concertRepo;
        this.categoryRepo = categoryRepo;
        this.inventoryRepo = inventoryRepo;
    }

    public Page<ConcertListItem> list(Pageable pageable) {
        return concertRepo.findAll(pageable).map(this::toListItem);
    }

    public ConcertDetailResponse getDetail(Long concertId) {
        var concert = concertRepo.findById(concertId)
                .orElseThrow(() -> new EntityNotFoundException("Concert not found: " + concertId));

        var categories = categoryRepo.findByConcertId(concertId)
                .stream()
                .map(cat -> {
                    var inv = inventoryRepo.findByTicketCategoryId(cat.getId()).orElse(null);
                    return new CategoryItem(
                            cat.getId(),
                            cat.getType(),
                            cat.getPrice(),
                            inv != null ? inv.getTotalSeats() : 0,
                            inv != null ? inv.getAvailableSeats() : 0);
                })
                .collect(Collectors.toList());

        return new ConcertDetailResponse(
                concert.getId(),
                concert.getName(),
                concert.getArtist(),
                concert.getVenue(),
                concert.getStartTime(),
                concert.getStatus(),
                categories);
    }

    @Transactional
    public ConcertDetailResponse create(CreateConcertRequest req) {
        var concert = new Concert();
        concert.setName(req.name());
        concert.setArtist(req.artist());
        concert.setVenue(req.venue());
        concert.setStartTime(req.startTime());
        concert.setStatus(req.status());
        concert = concertRepo.save(concert);

        for (var c : req.categories()) {
            var cat = new TicketCategory();
            cat.setConcert(concert);
            cat.setType(c.type()); // ✅ enum langsung
            cat.setPrice(c.price()); // ✅ BigDecimal langsung
            cat = categoryRepo.save(cat);

            var inv = new Inventory();
            inv.setTicketCategory(cat);
            inv.setTotalSeats(c.totalSeats());
            inv.setAvailableSeats(c.totalSeats());
            inv.setReservedSeats(0);
            inventoryRepo.save(inv);
        }

        return getDetail(concert.getId());
    }

    private ConcertListItem toListItem(Concert c) {
        return new ConcertListItem(
                c.getId(),
                c.getName(),
                c.getArtist(),
                c.getVenue(),
                c.getStartTime(),
                c.getStatus());
    }

    public SettlementResponse getSettlement(Long concertId) {
        // sementara return basic biar endpoint jalan dulu
        return new SettlementResponse(
                concertId,
                0L,
                0L,
                BigDecimal.ZERO);
    }

    @Transactional
    public ConcertDetailResponse update(Long id, UpdateConcertRequest req) {

        var concert = concertRepo.findById(id)
                .orElseThrow(() -> new RuntimeException("Concert not found"));

        concert.setName(req.name());
        concert.setArtist(req.artist());
        concert.setVenue(req.venue());
        concert.setStartTime(req.startTime());
        concert.setStatus(req.status());

        concert = concertRepo.save(concert);

        return getDetail(concert.getId());
    }

}
