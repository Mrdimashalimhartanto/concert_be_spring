package com.dimas.concert_ticketing.controller;

import com.dimas.concert_ticketing.dto.concert.*;
import com.dimas.concert_ticketing.services.ConcertService;
import com.dimas.concert_ticketing.services.PricingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/concerts")
public class ConcertController {

    private final ConcertService concertService;
    private final PricingService pricingService;

    public ConcertController(ConcertService concertService, PricingService pricingService) {
        this.concertService = concertService;
        this.pricingService = pricingService;
    }

    @GetMapping
    public Page<ConcertListItem> list(@RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return concertService.list(PageRequest.of(page, size));
    }

    @GetMapping("/{id}")
    public ConcertDetailResponse detail(@PathVariable Long id) {
        return concertService.getDetail(id);
    }

    @PostMapping
    public ConcertDetailResponse create(@Valid @RequestBody CreateConcertRequest req) {
        return concertService.create(req);
    }

    @GetMapping("/{id}/pricing")
    public PricingResponse pricing(@PathVariable Long id) {
        return pricingService.getPricing(id);
    }

    @GetMapping("/{id}/availability")
    public AvailabilityResponse availability(@PathVariable Long id) {
        var pricing = pricingService.getPricing(id);
        return new AvailabilityResponse(pricing.concertId(), pricing.categories());
    }

    // Get id settlement
    @GetMapping("/{id}/settlement")
    public SettlementResponse settlement(@PathVariable Long id) {
        return concertService.getSettlement(id);
    }

    @PutMapping("/{id}")
    public ConcertDetailResponse update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateConcertRequest req) {
        return concertService.update(id, req);
    }

}
