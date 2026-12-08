package com.metrodata.serverapp.dto.response;

import com.metrodata.serverapp.entity.Booking;
import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Getter
@AllArgsConstructor
public class BookingResponse {

    private UUID id;
    private String title;
    private List<RoomResponse> rooms;
    private LocalDateTime startAt;
    private LocalDateTime endAt;
    private Integer participantCount;
    private String notes;
    private Booking.BookingStatus status;
    private BookerResponse booker;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
