package com.hk.ticketbooking.app.mapper;
import com.hk.ticketbooking.app.dto.EventRequestDto;
import com.hk.ticketbooking.app.dto.EventResponseDto;
import com.hk.ticketbooking.app.model.Event;
import com.hk.ticketbooking.app.model.enums.SeatStatus;
import org.mapstruct.Mapper;

import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

import java.lang.annotation.Target;

@Mapper(componentModel = "spring")
public interface EventMapper {

    Event toEntity(EventRequestDto dto);

    @Mapping(target = "totalSeats", expression = "java(event.getSeats() == null ? 0:event.getSeats().size())")
    @Mapping(target = "availableSeats", expression = "java((int)countAvailable(event))")
    EventResponseDto toResponseDto(Event event);

    default long countAvailable(Event event){
        if (event.getSeats() == null) return 0;
        return event.getSeats().stream().filter(s -> s.getStatus() == SeatStatus.AVAILABLE).count();
    }

    void updateEntityFromDto(EventRequestDto dto, @MappingTarget Event entity);
}
