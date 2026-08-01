package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.dto.SeatRequestDto;
import com.hk.ticketbooking.app.dto.SeatResponseDto;

import java.util.List;

public interface SeatService {

    SeatResponseDto create(SeatRequestDto dto);
    SeatResponseDto getById(Long id);
    List<SeatResponseDto> getByEventId(Long eventId);
    SeatResponseDto update(Long id, SeatRequestDto dto);
    void delete(Long id);
}
