package com.dimas.concert_ticketing.services;

import com.dimas.concert_ticketing.dto.transaction.TransactionListItemResponse;
import com.dimas.concert_ticketing.entity.Transaction;
import com.dimas.concert_ticketing.enums.TransactionStatus;
import com.dimas.concert_ticketing.repository.TransactionRepository;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.criteria.JoinType;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepo;

    public TransactionService(TransactionRepository transactionRepo) {
        this.transactionRepo = transactionRepo;
    }

    @Transactional(readOnly = true)
    public List<TransactionListItemResponse> list(TransactionStatus status, LocalDateTime from, LocalDateTime to) {

        Specification<Transaction> spec = Specification.where(fetchForList());

        if (status != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), status));
        }
        if (from != null) {
            spec = spec.and((root, q, cb) -> cb.greaterThanOrEqualTo(root.get("createdAt"), from));
        }
        if (to != null) {
            spec = spec.and((root, q, cb) -> cb.lessThanOrEqualTo(root.get("createdAt"), to));
        }

        return transactionRepo.findAll(spec)
                .stream()
                .map(this::toListItem)
                .toList();
    }

    /**
     * Fetch join supaya mapping aman (hindari LazyInitialization + N+1)
     */
    private Specification<Transaction> fetchForList() {
        return (root, query, cb) -> {
            // kalau query count (pagination), jangan fetch
            if (query.getResultType() != Long.class) {
                root.fetch("booking", JoinType.LEFT).fetch("concert", JoinType.LEFT);
                query.distinct(true);
            }
            return cb.conjunction();
        };
    }

    private TransactionListItemResponse toListItem(Transaction t) {
        var booking = t.getBooking();
        var concert = (booking != null) ? booking.getConcert() : null;

        return new TransactionListItemResponse(
                t.getId(),
                t.getReferenceNo(), // ✅ aktifin ini kalau field ada di entity
                booking != null ? booking.getId() : null,
                booking != null ? booking.getBuyerEmail() : null,
                concert != null ? concert.getName() : null,
                t.getStatus(),
                t.getAmount(),
                t.getCreatedAt()
        );
    }
}
