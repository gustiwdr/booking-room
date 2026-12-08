package com.metrodata.serverapp.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class RoomResponse {

    private UUID id;
    private String name;
    private List<FacilityResponse> facilities;
    private String location;
    private Integer capacity;
    private String description;
    private Boolean isJoinable;
    private Boolean isActive;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
