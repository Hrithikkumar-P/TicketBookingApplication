package com.hk.ticketbooking.app.repository;

import com.hk.ticketbooking.app.model.Booking;
import com.hk.ticketbooking.app.model.User;
import com.hk.ticketbooking.app.model.enums.BookingStatus;

import java.awt.print.Book;
import java.util.List;
import java.util.Optional;

public interface BookingRepository {

    List<User> findByUserId(Long userId);

    List<User> findByUserIdAndStatus(Long userId, BookingStatus status);

    Optional<Booking> findBySeatIdAndStatusNot(Long seatId, BookingStatus status);
}
