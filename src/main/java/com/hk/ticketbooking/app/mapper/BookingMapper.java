package com.hk.ticketbooking.app.mapper;

import com.hk.ticketbooking.app.dto.BookingResponseDto;
import com.hk.ticketbooking.app.model.Booking;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BookingMapper {

    @Mapping(target = "userId", source = "user.id")
    @Mapping(target = "seatId", source = "seat.id")
    @Mapping(target = "seatNumber", source = "seat.seatNumber")
    @Mapping(target = "eventId", source = "event.id")
    @Mapping(target = "eventName", source = "event.name")
    BookingResponseDto toResponseDto(Booking booking);
}
