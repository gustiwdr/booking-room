package com.metrodata.serverapp.dto.request;

import com.metrodata.serverapp.util.StringTrimDeserializer;
import jakarta.validation.Valid;
import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import tools.jackson.databind.annotation.JsonDeserialize;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
public class BookingRequest {

    @NotBlank
    @JsonDeserialize(using = StringTrimDeserializer.class)
    private String title;

    @NotEmpty
    private List<@NotNull UUID> roomIds;

    @NotNull
    private LocalDateTime startAt;

    @NotNull
    private LocalDateTime endAt;

    @AssertTrue(message = "The end time must be after the start time.")
    public boolean isTimeRangeValid() {
        return startAt == null || endAt == null || endAt.isAfter(startAt);
    }

    @AssertTrue(message = "Bookings are available only Monday–Saturday, 08:00–22:00, and must be completed on the same day.")
    public boolean isWithinAllowedBookingWindow() {
        if (startAt == null || endAt == null) {
            return true; // @NotNull memvalidasi field yang kosong
        }

        return startAt.getDayOfWeek() != DayOfWeek.SUNDAY
                && startAt.toLocalDate().equals(endAt.toLocalDate())
                && !startAt.toLocalTime().isBefore(LocalTime.of(8, 0))
                && !endAt.toLocalTime().isAfter(LocalTime.of(22, 0));
    }

    @Positive
    private Integer participantCount;

    private String notes;

    @NotNull
    @Valid
    private BookerRequest booker;
}
