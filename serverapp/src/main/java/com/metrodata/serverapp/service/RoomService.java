package com.metrodata.serverapp.service;

import com.metrodata.serverapp.dto.request.RoomRequest;
import com.metrodata.serverapp.dto.response.RoomResponse;
import com.metrodata.serverapp.entity.Facility;
import com.metrodata.serverapp.entity.Room;
import com.metrodata.serverapp.exception.ResourceInUseException;
import com.metrodata.serverapp.exception.ResourceNotFoundException;
import com.metrodata.serverapp.mapper.RoomMapper;
import com.metrodata.serverapp.repository.BookingRepository;
import com.metrodata.serverapp.repository.FacilityRepository;
import com.metrodata.serverapp.repository.RoomRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomMapper roomMapper;
    private final FacilityRepository facilityRepository;
    private final BookingRepository bookingRepository;

    @Transactional(readOnly = true)
    public Page<RoomResponse> getAllRooms(Pageable pageable) {
        return roomRepository.findAll(pageable).map(roomMapper::toResponse);
    }

    @Transactional(readOnly = true)
    public RoomResponse getRoomById(UUID id) {

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found."));

        return roomMapper.toResponse(room);
    }

    @Transactional
    public RoomResponse createRoom(RoomRequest request) {

        Set<Facility> facilities = getValidatedFacilities(request.getFacilityIds());

        Room room = roomMapper.toEntity(request);
        room.setFacilities(facilities);
        Room savedRoom = roomRepository.save(room);

        syncJoinableRooms(savedRoom, request.getJoinableRoomIds());
        savedRoom = roomRepository.saveAndFlush(savedRoom);

        return roomMapper.toResponse(savedRoom);
    }

    @Transactional
    public RoomResponse updateRoom(UUID id, RoomRequest request) {

        Room existingRoom = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found."));

        Set<Facility> facilities = getValidatedFacilities(request.getFacilityIds());

        roomMapper.updateEntityFromRequest(request, existingRoom);
        existingRoom.setFacilities(facilities);

        syncJoinableRooms(existingRoom, request.getJoinableRoomIds());
        Room updatedRoom = roomRepository.saveAndFlush(existingRoom);

        return roomMapper.toResponse(updatedRoom);
    }

    @Transactional
    public void deleteRoom(UUID id) {

        Room room = roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Room not found."));

        if (bookingRepository.existsByRoomsId(id)) {
            throw new ResourceInUseException("Cannot delete room because it is associated with existing bookings.");
        }

        // lepaskan relasi dua arah sebelum room dihapus
        for (Room partner : new HashSet<>(room.getJoinableRooms())) {
            partner.getJoinableRooms().remove(room);
        }
        room.getJoinableRooms().clear();

        roomRepository.delete(room);
    }

    private Set<Facility> getValidatedFacilities(List<UUID> facilityIds) {

        // ubah ke Set untuk memastikan tidak ada UUID duplikat yang dikirim client
        Set<UUID> requestedFacilityIds = new HashSet<>(facilityIds);

        List<Facility> existingFacilities = facilityRepository.findAllById(requestedFacilityIds);

        if (existingFacilities.size() != requestedFacilityIds.size()) {
            throw new ResourceNotFoundException("Some or all facility IDs are not found.");
        }

        return new HashSet<>(existingFacilities);
    }

    private void syncJoinableRooms(Room room, List<UUID> joinableRoomIds) {

        if (room.getJoinableRooms() != null) {
            for (Room oldPartner : new HashSet<>(room.getJoinableRooms())) {
                oldPartner.getJoinableRooms().remove(room);
            }
            room.getJoinableRooms().clear();
        } else {
            room.setJoinableRooms(new HashSet<>());
        }

        // jika isJoinable false atau belum ada pasangan yang dipilih, selesai
        if (!Boolean.TRUE.equals(room.getIsJoinable()) || joinableRoomIds == null || joinableRoomIds.isEmpty()) {
            return;
        }

        // validasi agar tidak memilih dirinya sendiri
        Set<UUID> uniquePartnerIds = new HashSet<>(joinableRoomIds);
        if (room.getId() != null && uniquePartnerIds.contains(room.getId())) {
            throw new IllegalArgumentException("A room cannot be joined with itself.");
        }

        // cek keberadaan semua ruangan pasangan di database
        List<Room> partners = roomRepository.findAllById(uniquePartnerIds);
        if (partners.size() != uniquePartnerIds.size()) {
            throw new ResourceNotFoundException("Some or all joinable room IDs are not found.");
        }

        // pastikan semua pasangan juga berstatus isJoinable = true dan sambungkan dua arah
        for (Room partner : partners) {
            if (!Boolean.TRUE.equals(partner.getIsJoinable())) {
                throw new IllegalArgumentException("Room '" + partner.getName() + "' is not marked as joinable.");
            }
            room.getJoinableRooms().add(partner);
            partner.getJoinableRooms().add(room);
        }
    }
}
