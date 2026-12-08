package com.metrodata.serverapp.dto.request;

import com.metrodata.serverapp.util.StringTrimDeserializer;
import jakarta.validation.constraints.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class RoomRequest {

    @NotBlank
    @Size(max = 255)
    @JsonDeserialize(using = StringTrimDeserializer.class)
    private String name;

    @NotEmpty
    private List<@NotNull UUID> facilityIds;

    private List<@NotNull UUID> joinableRoomIds;

    @NotBlank
    @JsonDeserialize(using = StringTrimDeserializer.class)
    private String location;

    @NotNull
    @Positive
    private Integer capacity;

    private String description;

    @NotNull
    private Boolean isJoinable;

    @NotNull
    private Boolean isActive;
}
