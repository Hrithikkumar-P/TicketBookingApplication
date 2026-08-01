package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.dto.BookingRequestDto;
import com.hk.ticketbooking.app.dto.BookingResponseDto;

import java.util.List;

public interface BookingService {
    BookingResponseDto create(BookingRequestDto dto);
    BookingResponseDto getById(Long id);
    List<BookingResponseDto> getByUserId(Long userId);
    BookingResponseDto cancelBooking(Long id);
}
