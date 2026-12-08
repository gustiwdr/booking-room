package com.metrodata.serverapp.repository;

import com.metrodata.serverapp.entity.Booking;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

public interface BookingRepository extends JpaRepository<Booking, UUID> {

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        JOIN b.rooms r
        WHERE r.id IN :roomIds
            AND b.status <> com.metrodata.serverapp.entity.Booking.BookingStatus.CANCELLED
            AND b.deleted = false
            AND b.startAt < :endAt
            AND b.endAt > :startAt
    """)
    boolean existsOverlappingBooking(
            Set<UUID> roomIds,
            LocalDateTime startAt,
            LocalDateTime endAt
    );

    @Query("""
        SELECT COUNT(b) > 0 FROM Booking b
        JOIN b.rooms r
        WHERE r.id IN :roomIds
            AND b.id <> :excludeBookingId
            AND b.status <> com.metrodata.serverapp.entity.Booking.BookingStatus.CANCELLED
            AND b.deleted = false
            AND b.startAt < :endAt
            AND b.endAt > :startAt
    """)
    boolean existsOverlappingBookingForUpdate(
            Set<UUID> roomIds,
            UUID excludeBookingId,
            LocalDateTime startAt,
            LocalDateTime endAt
    );

    @EntityGraph(attributePaths = {"booker", "rooms"})
    @Query("""
    SELECT b FROM Booking b
    WHERE b.status = com.metrodata.serverapp.entity.Booking.BookingStatus.CONFIRMED
        AND b.reminderSentAt IS NULL
        AND b.deleted = false
        AND b.startAt > :now
        AND b.startAt <= :reminderThreshold
    """)
    List<Booking> findBookingsDueForReminder(
            LocalDateTime now,
            LocalDateTime reminderThreshold
    );

    // ambil daftar ID kandidat saja
    @Query("""
    SELECT b.id FROM Booking b
    WHERE b.status = com.metrodata.serverapp.entity.Booking.BookingStatus.CONFIRMED
        AND b.reminderSentAt IS NULL
        AND b.deleted = false
        AND b.startAt > :now
        AND b.startAt <= :reminderThreshold
    """)
    List<UUID> findDueBookingIdsForReminder(
            LocalDateTime now,
            LocalDateTime reminderThreshold
    );

    // klaim secara atomik: hanya 1 instance yang akan mendapat return value 1
    @Modifying
    @Query("""
    UPDATE Booking b
    SET b.reminderSentAt = :claimedAt
    WHERE b.id = :id
        AND b.reminderSentAt IS NULL
        AND b.deleted = false
    """)
    int claimBookingForReminder(
            UUID id,
            LocalDateTime claimedAt
    );

    // kembalikan status jika email gagal terkirim agar bisa dicoba ulang di siklus berikutnya
    @Modifying
    @Query("""
    UPDATE Booking b
    SET b.reminderSentAt = NULL
    WHERE b.id = :id
    """)
    void releaseReminderClaim(UUID id);

    // ambil detail lengkap (dengan booker & rooms) hanya untuk booking yang berhasil diklaim
    @EntityGraph(attributePaths = {"booker", "rooms"})
    @Query("SELECT b FROM Booking b WHERE b.id = :id")
    Optional<Booking> findWithDetailsById(UUID id);

    boolean existsByRoomsId(UUID roomId);
}
