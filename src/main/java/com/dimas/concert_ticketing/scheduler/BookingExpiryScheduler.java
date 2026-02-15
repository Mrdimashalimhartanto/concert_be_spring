package com.dimas.concert_ticketing.scheduler;

import com.dimas.concert_ticketing.services.BookingService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class BookingExpiryScheduler {

    private static final Logger log = LoggerFactory.getLogger(BookingExpiryScheduler.class);

    private final BookingService bookingService;

    public BookingExpiryScheduler(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    // setiap 1 menit
    @Scheduled(fixedDelay = 60_000)
    public void run() {
        int count = bookingService.expirePendingBookings();
        if (count > 0) {
            log.info("Expired {} booking(s)", count);
        }
    }
}
