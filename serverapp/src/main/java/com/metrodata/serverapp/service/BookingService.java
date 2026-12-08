package com.metrodata.serverapp.service;

import com.metrodata.serverapp.annotation.ActiveOnly;
import com.metrodata.serverapp.dto.request.BookerRequest;
import com.metrodata.serverapp.dto.request.BookingRequest;
import com.metrodata.serverapp.dto.response.BookingResponse;
import com.metrodata.serverapp.entity.Booker;
import com.metrodata.serverapp.entity.Booking;
import com.metrodata.serverapp.entity.Room;
import com.metrodata.serverapp.exception.ResourceInUseException;
import com.metrodata.serverapp.exception.ResourceNotFoundException;
import com.metrodata.serverapp.mapper.BookerMapper;
import com.metrodata.serverapp.mapper.BookingMapper;
import com.metrodata.serverapp.repository.BookerRepository;
import com.metrodata.serverapp.repository.BookingRepository;
import com.metrodata.serverapp.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final BookingRepository bookingRepository;
    private final BookingMapper bookingMapper;
    private final RoomRepository roomRepository;
    private final BookerRepository bookerRepository;
    private final BookerMapper bookerMapper;

    @ActiveOnly
    @Transactional(readOnly = true)
    public Page<BookingResponse> getAllBookings(Pageable pageable) {
        return bookingRepository.findAll(pageable).map(bookingMapper::toResponse);
    }

    @ActiveOnly
    @Transactional(readOnly = true)
    public BookingResponse getBookingById(UUID id) {

        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        return bookingMapper.toResponse(booking);
    }

    @ActiveOnly
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponse createBooking(BookingRequest request) {

        Set<UUID> requestedRoomIds = new HashSet<>(request.getRoomIds());
        Set<Room> validRooms = getValidatedActiveRooms(requestedRoomIds);

        validateRoomCapacity(validRooms, request.getParticipantCount());

        // cek bentrok jadwal untuk booking baru
        if (bookingRepository.existsOverlappingBooking(requestedRoomIds, request.getStartAt(), request.getEndAt())) {
            throw new ResourceInUseException("One or more selected rooms are already booked for the selected time range.");
        }

        Booker booker = getOrCreateBooker(request.getBooker());

        Booking booking = bookingMapper.toEntity(request);
        booking.setRooms(validRooms);
        booking.setBooker(booker);
        booking.setStatus(Booking.BookingStatus.CONFIRMED);
        Booking savedBooking = bookingRepository.save(booking);

        return bookingMapper.toResponse(savedBooking);
    }

    @ActiveOnly
    @Transactional(isolation = Isolation.READ_COMMITTED)
    public BookingResponse updateBooking(UUID id, BookingRequest request) {

        Booking existingBooking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        Set<UUID> requestedRoomIds = new HashSet<>(request.getRoomIds());
        Set<Room> validRooms = getValidatedActiveRooms(requestedRoomIds);

        validateRoomCapacity(validRooms, request.getParticipantCount());

        // cek bentrok jadwal dengan mengecualikan id booking ini sendiri
        if (bookingRepository.existsOverlappingBookingForUpdate(requestedRoomIds, id, request.getStartAt(), request.getEndAt())) {
            throw new ResourceInUseException("One or more selected rooms are already booked for the selected time range.");
        }

        Booker booker = getOrCreateBooker(request.getBooker());

        boolean isStartTimeChanged = !existingBooking.getStartAt().equals(request.getStartAt());

        bookingMapper.updateEntityFromRequest(request, existingBooking);
        existingBooking.setRooms(validRooms);
        existingBooking.setBooker(booker);

        // reset reminderSentAt jika jam mulai (startAt) berubah -> reminder dikirim ulang untuk jadwal baru
        if (isStartTimeChanged) {
            existingBooking.setReminderSentAt(null);
        }

        Booking updatedBooking = bookingRepository.saveAndFlush(existingBooking);

        return bookingMapper.toResponse(updatedBooking);
    }

    @ActiveOnly
    @Transactional
    public BookingResponse cancelBooking(UUID id) {

        Booking existingBooking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Booking not found."));

        existingBooking.setStatus(Booking.BookingStatus.CANCELLED);
        Booking updatedBooking = bookingRepository.saveAndFlush(existingBooking);

        return bookingMapper.toResponse(updatedBooking);
    }

    @ActiveOnly
    @Transactional
    public void deleteBooking(UUID id) {

        if (!bookingRepository.existsById(id)) {
            throw new ResourceNotFoundException("Booking not found.");
        }

        bookingRepository.deleteById(id);
    }

    private Set<Room> getValidatedActiveRooms(Set<UUID> requestedRoomIds) {

        List<Room> existingRooms = roomRepository.findAllByIdInWithLock(requestedRoomIds);

        if (existingRooms.size() != requestedRoomIds.size()) {
            throw new ResourceNotFoundException("Some or all room IDs are not found.");
        }

        boolean hasInactiveRoom = existingRooms.stream()
                .anyMatch(room -> !Boolean.TRUE.equals(room.getIsActive()));

        if (hasInactiveRoom) {
            throw new IllegalArgumentException("One or more selected rooms are currently inactive.");
        }

        if (existingRooms.size() > 1) {
            validateJoinableRooms(existingRooms);
        }

        return new HashSet<>(existingRooms);
    }

    private void validateJoinableRooms(List<Room> rooms) {
        for (Room room : rooms) {
            // pastikan status isJoinable = true
            if (!Boolean.TRUE.equals(room.getIsJoinable())) {
                throw new IllegalArgumentException(
                        "Room '" + room.getName() + "' cannot be joined with other rooms."
                );
            }

            // pastikan ruangan ini memang berpasangan dengan semua ruangan lain yang dipilih
            for (Room otherRoom : rooms) {
                if (!room.getId().equals(otherRoom.getId()) && !room.getJoinableRooms().contains(otherRoom)) {
                    throw new IllegalArgumentException(
                            "Room '" + room.getName() + "' cannot be joined with '" + otherRoom.getName() + "'."
                    );
                }
            }
        }
    }

    private void validateRoomCapacity(Set<Room> rooms, Integer participantCount) {

        if (participantCount == null) return;

        int totalCapacity = rooms.stream()
                .mapToInt(Room::getCapacity)
                .sum();

        if (participantCount > totalCapacity) {
            throw new IllegalArgumentException(
                    "Participant count (" + participantCount + ") exceeds total room capacity (" + totalCapacity + ")."
            );
        }
    }

    private Booker getOrCreateBooker(BookerRequest request) {

        String normalizedEmail = request.getEmail()
                .trim()
                .toLowerCase(Locale.ROOT);

        return bookerRepository.findByEmailIgnoreCase(normalizedEmail)
                .map(existingBooker -> {
                    existingBooker.setEmail(normalizedEmail);
                    existingBooker.setName(request.getName());
                    existingBooker.setDepartment(request.getDepartment());
                    return bookerRepository.save(existingBooker);
                })
                .orElseGet(() -> {
                    Booker newBooker = bookerMapper.toEntity(request);
                    newBooker.setEmail(normalizedEmail);
                    return bookerRepository.save(newBooker);
                });
    }
}
