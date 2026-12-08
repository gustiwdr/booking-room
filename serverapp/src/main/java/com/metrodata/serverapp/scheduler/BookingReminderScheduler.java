package com.metrodata.serverapp.scheduler;

import com.metrodata.serverapp.repository.BookingRepository;
import com.metrodata.serverapp.service.EmailService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.List;
import java.util.UUID;

@Slf4j
@Component
@RequiredArgsConstructor
public class BookingReminderScheduler {

    private static final ZoneId JAKARTA_ZONE = ZoneId.of("Asia/Jakarta");
    private static final long CLAIM_LEASE_MINUTES = 10;

    private final BookingRepository bookingRepository;
    private final EmailService emailService;
    private final TransactionTemplate transactionTemplate;

    @Scheduled(fixedRate = 60000)
    public void processBookingReminders() {
        LocalDateTime now = LocalDateTime.now(JAKARTA_ZONE);
        LocalDateTime threshold = now.plusMinutes(30);
        LocalDateTime claimExpiredBefore = now.minusMinutes(CLAIM_LEASE_MINUTES);

        List<UUID> candidateIds = bookingRepository.findDueBookingIdsForReminder(
                now, threshold, claimExpiredBefore
        );

        for (UUID bookingId : candidateIds) {
            processSingleReminder(bookingId, now, threshold, claimExpiredBefore);
        }
    }

    private void processSingleReminder(
            UUID bookingId,
            LocalDateTime now,
            LocalDateTime threshold,
            LocalDateTime claimExpiredBefore
    ) {
        UUID claimToken = UUID.randomUUID();

        // klaim atomik dalam transaksi singkat yang langsung di-commit ke database
        Boolean claimed = transactionTemplate.execute(status ->
                bookingRepository.claimBookingForReminder(
                        bookingId,
                        claimToken,
                        now,
                        now,
                        threshold,
                        claimExpiredBefore
                ) == 1
        );

        // jika 0 (sudah diklaim instance lain), langsung skip
        if (!Boolean.TRUE.equals(claimed)) {
            return;
        }

        // hanya instance pemenang klaim yang mengambil detail dan mengirim email
        try {
            var booking = bookingRepository.findReminderDetails(bookingId, claimToken);

            if (booking.isEmpty()) {
                releaseClaim(bookingId, claimToken);
                return;
            }

            emailService.sendBookingReminder(booking.get());

            LocalDateTime sentAt = LocalDateTime.now(JAKARTA_ZONE);
            Integer markedSent = transactionTemplate.execute(status ->
                    bookingRepository.markReminderSent(bookingId, claimToken, sentAt)
            );

            if (!Integer.valueOf(1).equals(markedSent)) {
                log.warn("Reminder email sent, but booking {} could not be marked as sent", bookingId);
            }
        } catch (Exception e) {
            log.error("Failed to send reminder email for booking ID {}", bookingId, e);
            releaseClaim(bookingId, claimToken);
        }
    }

    private void releaseClaim(UUID bookingId, UUID claimToken) {
        transactionTemplate.executeWithoutResult(status ->
                bookingRepository.releaseReminderClaim(bookingId, claimToken)
        );
    }
}