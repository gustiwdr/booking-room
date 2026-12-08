package com.metrodata.serverapp.repository;

import com.metrodata.serverapp.entity.Room;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Set;
import java.util.UUID;

public interface RoomRepository extends JpaRepository<Room, UUID> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @EntityGraph(attributePaths = {"joinableRooms"})
    @Query("SELECT r FROM Room r WHERE r.id IN :ids ORDER BY r.id ASC")
    List<Room> findAllByIdInWithLock(Set<UUID> ids);
}
