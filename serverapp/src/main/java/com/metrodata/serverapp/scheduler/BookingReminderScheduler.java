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

    private final BookingRepository bookingRepository;
    private final EmailService emailService;
    private final TransactionTemplate transactionTemplate;

    private static final ZoneId JAKARTA_ZONE = ZoneId.of("Asia/Jakarta");

    @Scheduled(fixedRate = 60000, zone = "Asia/Jakarta")
    public void processBookingReminders() {
        LocalDateTime now = LocalDateTime.now(JAKARTA_ZONE);
        LocalDateTime reminderThreshold = now.plusMinutes(30);

        List<UUID> candidateIds = bookingRepository.findDueBookingIdsForReminder(now, reminderThreshold);

        for (UUID bookingId : candidateIds) {
            processSingleReminder(bookingId);
        }
    }

    private void processSingleReminder(UUID bookingId) {
        // klaim atomik dalam transaksi singkat yang langsung di-commit ke database
        Boolean isClaimed = transactionTemplate.execute(status -> {
            int updatedRows = bookingRepository.claimBookingForReminder(bookingId, LocalDateTime.now());
            return updatedRows == 1;
        });

        // jika 0 (sudah diklaim instance lain), langsung skip
        if (!Boolean.TRUE.equals(isClaimed)) {
            return;
        }

        // hanya instance pemenang klaim yang mengambil detail dan mengirim email
        try {
            bookingRepository.findWithDetailsById(bookingId)
                    .ifPresent(emailService::sendBookingReminder);
        } catch (Exception e) {
            log.error("Failed to send reminder email for booking ID {}, releasing claim: {}", bookingId, e.getMessage());
            // batalkan klaim jika SMTP error agar bisa di-retry pada menit berikutnya
            transactionTemplate.executeWithoutResult(status ->
                    bookingRepository.releaseReminderClaim(bookingId)
            );
        }
    }
}