package com.dimas.concert_ticketing.services;

import com.dimas.concert_ticketing.dto.booking.BookingDetailResponse;
import com.dimas.concert_ticketing.dto.booking.BookingListItemResponse;
import com.dimas.concert_ticketing.dto.booking.BookingResponse;
import com.dimas.concert_ticketing.dto.booking.CancelBookingResponse;
import com.dimas.concert_ticketing.dto.booking.CreateBookingRequest;
import com.dimas.concert_ticketing.entity.Booking;
import com.dimas.concert_ticketing.entity.IdempotencyKey;
import com.dimas.concert_ticketing.entity.LedgerEntry;
import com.dimas.concert_ticketing.entity.Transaction;
import com.dimas.concert_ticketing.enums.BookingState;
import com.dimas.concert_ticketing.enums.IdempotencyStatus;
import com.dimas.concert_ticketing.enums.LedgerType;
import com.dimas.concert_ticketing.enums.TransactionStatus;
import com.dimas.concert_ticketing.repository.*;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    private static final int HOLD_MINUTES = 15;

    private final ConcertRepository concertRepo;
    private final TicketCategoryRepository categoryRepo;
    private final InventoryRepository inventoryRepo;
    private final BookingRepository bookingRepo;
    private final LedgerEntryRepository ledgerRepo;
    private final IdempotencyKeyRepository idempoRepo;

    // ✅ NEW: transaction repo
    private final TransactionRepository transactionRepo;

    private final ObjectMapper objectMapper;

    public BookingService(
            ConcertRepository concertRepo,
            TicketCategoryRepository categoryRepo,
            InventoryRepository inventoryRepo,
            BookingRepository bookingRepo,
            LedgerEntryRepository ledgerRepo,
            IdempotencyKeyRepository idempoRepo,
            TransactionRepository transactionRepo,
            ObjectMapper objectMapper
    ) {
        this.concertRepo = concertRepo;
        this.categoryRepo = categoryRepo;
        this.inventoryRepo = inventoryRepo;
        this.bookingRepo = bookingRepo;
        this.ledgerRepo = ledgerRepo;
        this.idempoRepo = idempoRepo;
        this.transactionRepo = transactionRepo;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public BookingResponse create(CreateBookingRequest req, String idempotencyKey) {

        // =========================
        // 1) IDEMPOTENCY (optional)
        // =========================
        IdempotencyKey idk = null;
        if (idempotencyKey != null && !idempotencyKey.isBlank()) {
            var existing = idempoRepo.findByKey(idempotencyKey).orElse(null);

            // kalau sudah completed, balikin response lama
            if (existing != null && existing.getStatus() == IdempotencyStatus.COMPLETED) {
                try {
                    return objectMapper.readValue(existing.getResponseBody(), BookingResponse.class);
                } catch (Exception ignore) {
                    // kalau parse gagal, lanjut normal
                }
            }

            // kalau belum ada, create IN_PROGRESS
            if (existing == null) {
                idk = new IdempotencyKey();
                idk.setKey(idempotencyKey);
                idk.setStatus(IdempotencyStatus.IN_PROGRESS);
                idk.setExpiresAt(LocalDateTime.now().plusHours(12));
                idk = idempoRepo.save(idk);
            } else {
                idk = existing; // IN_PROGRESS atau status lain
            }
        }

        // =========================
        // 2) VALIDATE RESOURCES
        // =========================
        var concert = concertRepo.findById(req.concertId())
                .orElseThrow(() -> new EntityNotFoundException("Concert not found: " + req.concertId()));

        var category = categoryRepo.findById(req.ticketCategoryId())
                .orElseThrow(() -> new EntityNotFoundException("TicketCategory not found: " + req.ticketCategoryId()));

        if (category.getConcert() == null || category.getConcert().getId() == null) {
            throw new IllegalStateException("TicketCategory.concert is NULL for ticketCategoryId=" + category.getId());
        }

        if (!category.getConcert().getId().equals(concert.getId())) {
            throw new IllegalArgumentException("ticketCategoryId does not belong to concertId");
        }

        // =========================
        // 3) PRICING (MUST NOT NULL)
        // =========================
        if (category.getPrice() == null) {
            throw new IllegalStateException("TicketCategory price is NULL for ticketCategoryId=" + category.getId());
        }

        BigDecimal pricePerTicket = category.getPrice();
        BigDecimal totalAmount = pricePerTicket.multiply(BigDecimal.valueOf(req.qty()));

        // =========================
        // 4) RESERVE STOCK (optimistic lock)
        // =========================
        var inv = inventoryRepo.findByTicketCategoryId(category.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Inventory not found for ticketCategoryId: " + category.getId()
                ));

        if (inv.getAvailableSeats() < req.qty()) {
            throw new IllegalArgumentException("Not enough seats. Available=" + inv.getAvailableSeats());
        }

        inv.setAvailableSeats(inv.getAvailableSeats() - req.qty());
        inv.setReservedSeats(inv.getReservedSeats() + req.qty());

        try {
            inventoryRepo.save(inv);
        } catch (OptimisticLockingFailureException e) {
            throw new IllegalStateException("Concurrent booking detected. Please retry.");
        }

        // =========================
        // 5) CREATE BOOKING
        // =========================
        var booking = new Booking();
        booking.setConcert(concert);
        booking.setTicketCategory(category);
        booking.setBuyerName(req.buyerName());
        booking.setBuyerEmail(req.buyerEmail());
        booking.setQty(req.qty());
        booking.setState(BookingState.PENDING_PAYMENT);
        booking.setPaymentMethod(req.paymentMethod());
        booking.setExpiresAt(LocalDateTime.now().plusMinutes(HOLD_MINUTES));

        booking.setPricePerTicket(pricePerTicket);
        booking.setTotalAmount(totalAmount);

        booking = bookingRepo.save(booking);

        // =========================
        // ✅ 5.1) CREATE TRANSACTION (biar transactions keisi)
        // =========================
        Transaction tx = new Transaction();
        tx.setBooking(booking);
        tx.setAmount(totalAmount);
        tx.setStatus(TransactionStatus.INITIATED);
        tx.setPaymentMethod(req.paymentMethod());
        tx.setCreatedAt(LocalDateTime.now());

        transactionRepo.save(tx);


        // Kalau entity lu sudah ada referenceNo nanti tinggal uncomment:
        // tx.setReferenceNo("TX-" + UUID.randomUUID().toString().replace("-", "").substring(0, 12).toUpperCase());

        transactionRepo.save(tx);

        // =========================
        // 6) LEDGER ENTRY (MUST set amount)
        // =========================
        var reserveLedger = new LedgerEntry();
        reserveLedger.setBooking(booking);
        reserveLedger.setType(LedgerType.RESERVE_STOCK);
        reserveLedger.setAmount(totalAmount);
        reserveLedger.setDescription("Reserve " + req.qty() + " seats for bookingId=" + booking.getId());
        ledgerRepo.save(reserveLedger);

        // =========================
        // 7) RESPONSE + SAVE IDEMPOTENCY
        // =========================
        var response = new BookingResponse(
                booking.getId(),
                booking.getState(),
                booking.getPaymentMethod(),
                booking.getExpiresAt()
        );

        if (idk != null) {
            try {
                idk.setStatus(IdempotencyStatus.COMPLETED);
                idk.setResponseCode(HttpStatus.CREATED.value());
                idk.setResponseBody(objectMapper.writeValueAsString(response));
                idempoRepo.save(idk);
            } catch (Exception ignore) {
                // booking tetap sukses
            }
        }

        return response;
    }

    @Transactional
    public CancelBookingResponse cancel(Long bookingId) {
        var booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found: " + bookingId));

        if (booking.getState() == BookingState.CANCELLED) {
            return new CancelBookingResponse(booking.getId(), booking.getState(), "Already cancelled");
        }
        if (booking.getState() == BookingState.CONFIRMED) {
            return new CancelBookingResponse(booking.getId(), booking.getState(), "Cannot cancel confirmed booking");
        }
        if (booking.getState() == BookingState.EXPIRED) {
            return new CancelBookingResponse(booking.getId(), booking.getState(), "Already expired");
        }

        booking.setState(BookingState.CANCELLED);
        bookingRepo.save(booking);

        releaseStock(booking);

        var ledger = new LedgerEntry();
        ledger.setBooking(booking);
        ledger.setType(LedgerType.RELEASE_STOCK);
        ledger.setAmount(safeAmount(booking.getTotalAmount()));
        ledger.setDescription("Cancel booking -> release " + booking.getQty() + " seats. bookingId=" + booking.getId());
        ledgerRepo.save(ledger);

        // OPTIONAL (kalau lu mau): update transaction jadi CANCELLED juga (kalau ada relasi)
        // transactionRepo.findByBookingId(bookingId).ifPresent(tx -> {
        //     tx.setStatus(TransactionStatus.CANCELLED);
        //     tx.setCancelledAt(LocalDateTime.now());
        //     transactionRepo.save(tx);
        // });

        return new CancelBookingResponse(booking.getId(), booking.getState(), "Cancelled");
    }

    @Transactional
    public int expirePendingBookings() {
        var expired = bookingRepo.findByStateAndExpiresAtBefore(BookingState.PENDING_PAYMENT, LocalDateTime.now());
        int count = 0;

        for (var b : expired) {
            b.setState(BookingState.EXPIRED);
            bookingRepo.save(b);

            releaseStock(b);

            var ledger = new LedgerEntry();
            ledger.setBooking(b);
            ledger.setType(LedgerType.RELEASE_STOCK);
            ledger.setAmount(safeAmount(b.getTotalAmount()));
            ledger.setDescription("Auto-expire -> release " + b.getQty() + " seats. bookingId=" + b.getId());
            ledgerRepo.save(ledger);

            count++;
        }
        return count;
    }

    private void releaseStock(Booking booking) {
        var inv = inventoryRepo.findByTicketCategoryId(booking.getTicketCategory().getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Inventory not found for ticketCategoryId: " + booking.getTicketCategory().getId()
                ));

        inv.setAvailableSeats(inv.getAvailableSeats() + booking.getQty());
        inv.setReservedSeats(inv.getReservedSeats() - booking.getQty());
        inventoryRepo.save(inv);
    }

    private BigDecimal safeAmount(BigDecimal amount) {
        return amount == null ? BigDecimal.ZERO : amount;
    }

    @Transactional(readOnly = true)
    public BookingDetailResponse getDetail(Long bookingId) {
        var booking = bookingRepo.findById(bookingId)
                .orElseThrow(() -> new EntityNotFoundException("Booking not found: " + bookingId));

        return new BookingDetailResponse(
                booking.getId(),
                booking.getConcert().getId(),
                booking.getTicketCategory().getId(),
                booking.getBuyerName(),
                booking.getBuyerEmail(),
                booking.getQty(),
                booking.getPricePerTicket(),
                booking.getTotalAmount(),
                booking.getPaymentMethod(),
                booking.getState(),
                booking.getExpiresAt(),
                booking.getCreatedAt()
        );
    }

    @Transactional(readOnly = true)
    public List<BookingListItemResponse> list(String buyerEmail) {
        var bookings = (buyerEmail != null && !buyerEmail.isBlank())
                ? bookingRepo.findByBuyerEmailOrderByCreatedAtDesc(buyerEmail)
                : bookingRepo.findAllByOrderByCreatedAtDesc();

        return bookings.stream()
                .map(b -> new BookingListItemResponse(
                        b.getId(),
                        b.getConcert().getId(),
                        b.getTicketCategory().getId(),
                        b.getBuyerName(),
                        b.getBuyerEmail(),
                        b.getQty(),
                        b.getTotalAmount(),
                        b.getPaymentMethod(),
                        b.getState(),
                        b.getCreatedAt(),
                        b.getExpiresAt()
                ))
                .toList();
    }
}
