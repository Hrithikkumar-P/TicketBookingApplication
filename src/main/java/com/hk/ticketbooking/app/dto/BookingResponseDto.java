package com.hk.ticketbooking.app.dto;

import com.hk.ticketbooking.app.model.enums.BookingStatus;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class BookingResponseDto {
    private Long id;
    private Long seatId;
    private Long userId;
    private String seatNumber;
    private Long eventId;
    private String eventName;
    private BookingStatus bookingStatus;
    private LocalDateTime bookedAt;
}
