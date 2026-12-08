package com.metrodata.serverapp.dto.request;

import com.metrodata.serverapp.util.StringTrimDeserializer;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.annotation.JsonDeserialize;

@Getter
@Setter
@NoArgsConstructor
public class FacilityRequest {

    @NotBlank
    @Size(max = 255)
    @JsonDeserialize(using = StringTrimDeserializer.class)
    private String name;
}
