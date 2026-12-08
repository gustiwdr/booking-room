package com.metrodata.serverapp.mapper;

import com.metrodata.serverapp.dto.request.BookingRequest;
import com.metrodata.serverapp.dto.response.BookingResponse;
import com.metrodata.serverapp.entity.Booking;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rooms", ignore = true)
    @Mapping(target = "booker", ignore = true)
    @Mapping(target = "reminderSentAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Booking toEntity(BookingRequest request);

    BookingResponse toResponse(Booking booking);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rooms", ignore = true)
    @Mapping(target = "booker", ignore = true)
    @Mapping(target = "reminderSentAt", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(BookingRequest request, @MappingTarget Booking booking);
}
