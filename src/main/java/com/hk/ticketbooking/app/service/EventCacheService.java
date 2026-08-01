package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.dto.EventResponseDto;
import com.hk.ticketbooking.app.exceptions.ResourceNotFoundException;
import com.hk.ticketbooking.app.mapper.EventMapper;
import com.hk.ticketbooking.app.model.Event;
import com.hk.ticketbooking.app.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class EventCacheService {

    private final EventRepository eventRepository;
    private final EventMapper eventMapper;

    @Cacheable(value = "eventById", key = "#id")
    @Transactional(readOnly = true)
    public EventResponseDto getCachedStaticEvent(Long id){
        Event event = eventRepository.findById(id).orElseThrow(() -> new ResourceNotFoundException("Event not found with ID: " + id));
        return eventMapper.toResponseDto(event);
    }
}
