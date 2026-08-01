package com.hk.ticketbooking.app.repository;

import com.hk.ticketbooking.app.model.Booking;
import com.hk.ticketbooking.app.model.User;
import com.hk.ticketbooking.app.model.enums.BookingStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.awt.print.Book;
import java.util.List;
import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {

    List<Booking> findByUserId(Long userId);

    List<Booking> findByUserIdAndStatus(Long userId, BookingStatus status);

    Optional<Booking> findBySeatIdAndStatusNot(Long seatId, BookingStatus status);
}
