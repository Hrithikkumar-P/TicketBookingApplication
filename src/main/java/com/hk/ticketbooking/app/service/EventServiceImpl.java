package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.dto.EventRequestDto;
import com.hk.ticketbooking.app.dto.EventResponseDto;
import com.hk.ticketbooking.app.dto.PageResponse;
import com.hk.ticketbooking.app.exceptions.InvalidDateRangeException;
import com.hk.ticketbooking.app.exceptions.ResourceNotFoundException;
import com.hk.ticketbooking.app.mapper.EventMapper;
import com.hk.ticketbooking.app.model.Event;
import com.hk.ticketbooking.app.repository.EventRepository;
import com.hk.ticketbooking.app.repository.specs.EventSpecifications;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.annotations.Cache;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class EventServiceImpl implements EventService{

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;
    private final EventCacheService eventCacheService;
    private final SeatAvailabilityService seatAvailabilityService;
    private final String NO_EVENTS_FOUND_MESSAGE = "Event lookup failed: id={} not found";

    @Override
    @Transactional
    @CacheEvict(value = "eventCatalog", allEntries = true)
    public EventResponseDto create(EventRequestDto dto){
        log.info("Creating event: name={}, city={}",dto.getName(),dto.getCity());
        Event event = eventMapper.toEntity(dto);

        Event saved = eventRepository.save(event);
        log.debug("Event persisted with the id: {}", saved.getId());

        return eventMapper.toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "eventById", key = "#id")
    public EventResponseDto getById(Long id){
        EventResponseDto dto = eventCacheService.getCachedStaticEvent(id);
        long liveAvailable = seatAvailabilityService.getAvailableSeatCount(id);
        dto.setAvailableSeats((int) liveAvailable);
        return dto;
    }

    @Override
    @Transactional(readOnly = true)
    public List<EventResponseDto> getAll(){
        log.info("Listing all the Events at {}", LocalDateTime.now());
        return eventRepository.findAll().stream().map(eventMapper::toResponseDto).toList();
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "eventById", key = "#id"),
            @CacheEvict(value = "eventCatalog", allEntries = true)
    })
    public EventResponseDto update(Long id, EventRequestDto dto){
        Event existingEvent = eventRepository.findById(id).orElseThrow(() ->{
            log.warn(NO_EVENTS_FOUND_MESSAGE,id);
                return new ResourceNotFoundException("No Events found with ID: " + id);
        });
        eventMapper.updateEntityFromDto(dto,existingEvent);
        Event updated = eventRepository.save(existingEvent);
        return eventMapper.toResponseDto(updated);
    }

    @Override
    @Transactional
    @Caching(evict = {
            @CacheEvict(value = "eventById", key = "#id"),
            @CacheEvict(value = "eventCatalog", allEntries = true)
    })
    public void delete(Long id){
        Event event = eventRepository.findById(id).orElseThrow(() -> {
            log.warn(NO_EVENTS_FOUND_MESSAGE,id);
            return new ResourceNotFoundException("No Event found with ID: " + id);
        });

        eventRepository.delete(event);
    }

    @Override
    @Transactional(readOnly = true)
    @Cacheable(value = "eventCatalog", key = "#city + ':' + #fromDate + ':' + #toDate + ':' + #pageable.pageNumber + ':' + #pageable.pageSize + ':' + #pageable.sort")
    public PageResponse<EventResponseDto> getAll(String city, LocalDateTime fromDate, LocalDateTime toDate, Pageable pageable){

        if (fromDate != null && toDate != null && fromDate.isAfter(toDate)){
            throw new InvalidDateRangeException("fromDate must not be after toDate");
        }

        log.debug("Cache miss — loading event catalog from DB, city={}", city);
        log.info("Listing all the Events by page wise at {} in {} between {} and {}",
                LocalDateTime.now(),city,fromDate,toDate);
        Specification<Event> spec = Specification
                .allOf(
                        EventSpecifications.hasCity(city),
                        EventSpecifications.eventDateFrom(fromDate),
                        EventSpecifications.eventDateTo(toDate)
                );

        Page<Event> eventPage = eventRepository.findAll(spec, pageable);
        Page<EventResponseDto> dtoPage = eventPage.map(eventMapper::toResponseDto);

        return PageResponse.from(dtoPage);
    }
}
