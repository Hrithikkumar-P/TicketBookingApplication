package com.hk.ticketbooking.app.dto;

import com.hk.ticketbooking.app.model.enums.SeatStatus;

import java.math.BigDecimal;

public interface SeatSummary {
    String getSeatNumber();
    SeatStatus getStatus();
    BigDecimal getPrice();
}
