package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.dto.EventRequestDto;
import com.hk.ticketbooking.app.dto.EventResponseDto;
import com.hk.ticketbooking.app.dto.PageResponse;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

public interface EventService {

    EventResponseDto create(EventRequestDto dto);
    EventResponseDto getById(Long id);
    List<EventResponseDto> getAll();
    EventResponseDto update(Long id,EventRequestDto dto);
    void delete(Long id);

    PageResponse<EventResponseDto> getAll(String city, LocalDateTime fromDate, LocalDateTime toDate, Pageable pageable);
}
