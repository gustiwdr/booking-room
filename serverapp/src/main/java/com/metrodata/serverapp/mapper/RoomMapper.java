package com.metrodata.serverapp.mapper;

import com.metrodata.serverapp.dto.request.RoomRequest;
import com.metrodata.serverapp.dto.response.RoomResponse;
import com.metrodata.serverapp.entity.Room;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface RoomMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "facilities", ignore = true)
    @Mapping(target = "joinableRooms", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Room toEntity(RoomRequest request);

    RoomResponse toResponse(Room room);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "facilities", ignore = true)
    @Mapping(target = "joinableRooms", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(RoomRequest request, @MappingTarget Room room);
}
