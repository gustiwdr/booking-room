package com.metrodata.serverapp.mapper;

import com.metrodata.serverapp.dto.request.FacilityRequest;
import com.metrodata.serverapp.dto.response.FacilityResponse;
import com.metrodata.serverapp.entity.Facility;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface FacilityMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rooms", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Facility toEntity(FacilityRequest request);

    FacilityResponse toResponse(Facility facility);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "rooms", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntityFromRequest(FacilityRequest request, @MappingTarget Facility facility);
}
