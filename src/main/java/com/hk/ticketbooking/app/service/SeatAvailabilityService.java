package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.model.enums.SeatStatus;
import com.hk.ticketbooking.app.repository.SeatRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
@Slf4j
public class SeatAvailabilityService {

    private final StringRedisTemplate redisTemplate;
    private final SeatRepository seatRepository;

    private static final Duration TTL = Duration.ofHours(1);

    private String key(Long eventId){
        return "seat:available:" + eventId;
    }

    // Caller always get the number back, Cache miss is invisible to them
    public long getAvailableSeatCount(Long eventId){
        String cached = redisTemplate.opsForValue().get(key(eventId));
        if(cached != null){
            return Long.parseLong(cached);
        }
        log.debug("Redis miss for Seat availability, eventId={} - computing from DB", eventId);
        return resync(eventId);
    }

    // Call when a booking is confirmed for the Seat
    public long decrement(Long eventId){
        Long updated = redisTemplate.opsForValue().decrement(key(eventId));
        if(updated == null || updated < 0){
            log.warn("Seat availability drifted to negative for eventId: {}, resyncing from DB", eventId);
        }
        return updated;
    }

    // Call when someone cancels the booking (or seat is cancelled)
    public long increment(Long eventId){
        return redisTemplate.opsForValue().increment(key(eventId));
    }

    // Forces a fresh count from the DB and repopulates Redis
    public long resync(Long eventId){
        long count = seatRepository.countByEventIdAndStatus(eventId, SeatStatus.AVAILABLE);
        redisTemplate.opsForValue().set(key(eventId), String.valueOf(count), TTL);
        return count;
    }

}
