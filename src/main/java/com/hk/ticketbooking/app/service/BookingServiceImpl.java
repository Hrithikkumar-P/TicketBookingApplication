package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.dto.BookingRequestDto;
import com.hk.ticketbooking.app.dto.BookingResponseDto;
import com.hk.ticketbooking.app.exceptions.ResourceNotFoundException;
import com.hk.ticketbooking.app.exceptions.SeatAlreadyBookedException;
import com.hk.ticketbooking.app.mapper.BookingMapper;
import com.hk.ticketbooking.app.model.Booking;
import com.hk.ticketbooking.app.model.Event;
import com.hk.ticketbooking.app.model.Seat;
import com.hk.ticketbooking.app.model.User;
import com.hk.ticketbooking.app.model.enums.BookingStatus;
import com.hk.ticketbooking.app.model.enums.SeatStatus;
import com.hk.ticketbooking.app.repository.BookingRepository;
import com.hk.ticketbooking.app.repository.EventRepository;
import com.hk.ticketbooking.app.repository.SeatRepository;
import com.hk.ticketbooking.app.repository.UserRepository;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.List;

public class BookingServiceImpl implements BookingService{

    private SeatRepository seatRepository;
    private UserRepository userRepository;
    private EventRepository eventRepository;
    private BookingRepository bookingRepository;
    private SeatAvailabilityService seatAvailabilityService;
    private BookingMapper bookingMapper;

    @Override
    @Transactional(propagation = Propagation.REQUIRED, isolation = Isolation.READ_COMMITTED)
    public BookingResponseDto create(BookingRequestDto dto) {
        Seat seat = seatRepository.findByIdForUpdate(dto.getSeatId())
                .orElseThrow(() -> new ResourceNotFoundException("No Seat found with the id: " + dto.getSeatId()));
        if(seat.getStatus() != SeatStatus.AVAILABLE){
            throw new SeatAlreadyBookedException("Seat " + seat.getSeatNumber() + " is already booked for this event");
        }

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with the id: " + dto.getUserId()));

        Event event = eventRepository.findById(dto.getEventId())
                .orElseThrow(() -> new ResourceNotFoundException("Event not found with the id: " + dto.getEventId()));

        seat.setStatus(SeatStatus.BOOKED);
        seatRepository.save(seat);

        Booking booking = Booking.builder()
                .user(user)
                .seat(seat)
                .event(event)
                .status(BookingStatus.CONFIRMED)
                .build();

        Booking saved = bookingRepository.save(booking);

        runAfterCommit(() -> seatAvailabilityService.decrement(event.getId()));

        return bookingMapper.toResponseDto(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public BookingResponseDto getById(Long id){
        return bookingRepository.findById(id)
                .map(bookingMapper::toResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("No booking found with th id: " + id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<BookingResponseDto> getByUserId(Long userId){
        return bookingRepository.findByUserId(userId)
                .stream()
                .map(bookingMapper::toResponseDto)
                .toList();
    }

    @Override
    @Transactional
    public BookingResponseDto cancelBooking(Long id){
        Booking booking = bookingRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("No booking found with the id: " + id));

        if(booking.getStatus() == BookingStatus.CANCELLED){
            // BOOKING Canceled already
            return bookingMapper.toResponseDto(booking);
        }

        Seat seat = booking.getSeat();
        seat.setStatus(SeatStatus.AVAILABLE);
        seatRepository.save(seat);

        booking.setStatus(BookingStatus.CANCELLED);
        Booking saved = bookingRepository.save(booking);

        Long eventId = booking.getEvent().getId();
        runAfterCommit(() -> seatAvailabilityService.increment(eventId));

        return bookingMapper.toResponseDto(saved);
    }



    private void runAfterCommit(Runnable action) {
        if(TransactionSynchronizationManager.isSynchronizationActive()){
            TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
                @Override
                public void afterCommit(){
                    action.run();
                }
            });
        }
    }
}
