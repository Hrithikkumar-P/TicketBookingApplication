package com.hk.ticketbooking.app.mapper;

import com.hk.ticketbooking.app.dto.SeatRequestDto;
import com.hk.ticketbooking.app.dto.SeatResponseDto;
import com.hk.ticketbooking.app.model.Seat;
import com.hk.ticketbooking.app.model.enums.SeatStatus;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface SeatMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "seatStatus", constant = "AVAILABLE")
    @Mapping(target = "event", ignore = true)
    Seat toEntity(SeatRequestDto dto);

    @Mapping(target = "eventId", source = "event.id")
    SeatResponseDto toResponseDto(Seat seat);

    void updateEntityFromDto(SeatRequestDto dto, @MappingTarget Seat entity);
}
