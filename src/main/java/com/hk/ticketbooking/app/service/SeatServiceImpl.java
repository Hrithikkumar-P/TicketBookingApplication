package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.dto.SeatRequestDto;
import com.hk.ticketbooking.app.dto.SeatResponseDto;
import com.hk.ticketbooking.app.exceptions.ResourceNotFoundException;
import com.hk.ticketbooking.app.mapper.SeatMapper;
import com.hk.ticketbooking.app.model.Event;
import com.hk.ticketbooking.app.model.Seat;
import com.hk.ticketbooking.app.repository.EventRepository;
import com.hk.ticketbooking.app.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatServiceImpl implements SeatService{

    private final SeatRepository seatRepository;
    private final EventRepository eventRepository;
    private final SeatMapper seatMapper;
    private final SeatAvailabilityService seatAvailabilityService;

    @Override
    @Transactional
    @CacheEvict(value = "seatsByEvent", key = "#dto.eventId")
    public SeatResponseDto create(SeatRequestDto dto){

        Event event = eventRepository.findById(dto.getEventId()).orElseThrow(() -> new ResourceNotFoundException("Event not found with the Id: " + dto.getEventId()));

        Seat seat = seatMapper.toEntity(dto);
        seat.setEvent(event);
        Seat saved = seatRepository.save(seat);

        seatAvailabilityService.resync(event.getId());
        return seatMapper.toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public SeatResponseDto getById(Long id){
        return seatRepository.findById(id).map(seatMapper::toResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("No Seat found with the ID: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "seatsByEvent", key = "#eventId")
    public List<SeatResponseDto> getByEventId(Long eventId){
        return seatRepository.findByEventId(eventId).stream()
                .map(seatMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    @CacheEvict(value = "seatsByEvent", key = "#result.id")
    public SeatResponseDto update(Long id, SeatRequestDto dto){
        Seat existing = seatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No Seat found in the ID: " + id));

        seatMapper.updateEntityFromDto(dto,existing);

        return seatMapper.toResponseDto(existing);
    }

    @Override
    @Transactional
    public void delete(Long id){
        Seat seat = seatRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No Seat found with the ID " + id));
        Long eventId = seat.getEvent().getId();
        seatRepository.delete(seat);
        seatAvailabilityService.resync(eventId);
        evictSeatsByEventCache(eventId);
    }

    @CacheEvict(value = "seatsByEvent", key = "#eventId")
    public void evictSeatsByEventCache(Long eventId){

    }
}
