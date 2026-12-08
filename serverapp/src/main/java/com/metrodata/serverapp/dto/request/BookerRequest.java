package com.metrodata.serverapp.dto.request;

import com.metrodata.serverapp.util.StringTrimDeserializer;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.annotation.JsonDeserialize;

@Getter
@Setter
@NoArgsConstructor
public class BookerRequest {

    @NotBlank
    @JsonDeserialize(using = StringTrimDeserializer.class)
    private String name;

    @NotBlank
    @Email
    @JsonDeserialize(using = StringTrimDeserializer.class)
    private String email;

    @NotBlank
    @JsonDeserialize(using = StringTrimDeserializer.class)
    private String department;
}
