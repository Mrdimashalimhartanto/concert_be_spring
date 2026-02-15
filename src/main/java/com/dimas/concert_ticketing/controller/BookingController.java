package com.dimas.concert_ticketing.controller;

import com.dimas.concert_ticketing.dto.booking.BookingDetailResponse;
import com.dimas.concert_ticketing.dto.booking.BookingListItemResponse;
import com.dimas.concert_ticketing.dto.booking.BookingResponse;
import com.dimas.concert_ticketing.dto.booking.CancelBookingResponse;
import com.dimas.concert_ticketing.dto.booking.CreateBookingRequest;
import com.dimas.concert_ticketing.services.BookingService;

import jakarta.validation.Valid;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;


@RestController
@RequestMapping("/api/v1/bookings")
public class BookingController {

    private final BookingService bookingService;

    public BookingController(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse create(@Valid @RequestBody CreateBookingRequest req,
                                  @RequestHeader(value = "Idempotency-Key", required = true) String idempotencyKey) {
        return bookingService.create(req, idempotencyKey);
    }

    @PostMapping("/{id}/cancel")
    public CancelBookingResponse cancel(@PathVariable Long id) {
        return bookingService.cancel(id);
    }
    

    // Get Booking Detail
    @GetMapping("/{bookingId}")
    public BookingDetailResponse getDetail(@PathVariable Long bookingId) {
        return bookingService.getDetail(bookingId);
    }

    @GetMapping
    public List<BookingListItemResponse> list(@RequestParam(required = false) String buyerEmail) {
        return bookingService.list(buyerEmail);
    }
    
}
