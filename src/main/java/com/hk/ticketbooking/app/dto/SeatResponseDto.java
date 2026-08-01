package com.hk.ticketbooking.app.dto;

import com.hk.ticketbooking.app.model.Event;
import com.hk.ticketbooking.app.model.enums.SeatStatus;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@RequiredArgsConstructor
@AllArgsConstructor
@Builder
public class SeatResponseDto {
    private Long id;
    private String seatNumber;
    private SeatStatus seatStatus;
    private Long eventId;
    private BigDecimal price;
}
