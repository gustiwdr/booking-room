package com.metrodata.serverapp.mapper;

import com.metrodata.serverapp.dto.request.BookerRequest;
import com.metrodata.serverapp.dto.response.BookerResponse;
import com.metrodata.serverapp.entity.Booker;
import org.mapstruct.*;

@Mapper(componentModel = "spring")
public interface BookerMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Booker toEntity(BookerRequest request);

    BookerResponse toResponse(Booker booker);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "bookings", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(BookerRequest request, @MappingTarget Booker booker);
}
