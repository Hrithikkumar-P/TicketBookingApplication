package com.hk.ticketbooking.app.repository;

import com.hk.ticketbooking.app.dto.SeatSummary;
import com.hk.ticketbooking.app.model.Seat;
import com.hk.ticketbooking.app.model.enums.SeatStatus;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface SeatRepository extends JpaRepository<Seat, Long> {

    List<Seat> findByEventIdAndStatus(Long eventId, SeatStatus seatStatus);

    long countByEventIdAndStatus(Long eventId, SeatStatus seatStatus);

    boolean existsByEventIdAndStatus(Long eventId, SeatStatus seatStatus);

    // native query -> finding cheapest seats, ordered and limited
    @Query(value = """
        SELECT s.* FROM seats s
        WHERE s.event_id = :eventId
        AND s.status = 'AVAILABLE'
        ORDER BY s.price ASC
        LIMIT :limit
        """, nativeQuery = true)
    List<Seat> findCheapestAvailableSeats(@Param("eventId") Long eventId, @Param("limit") int limit);

    List<Seat> findByEventId(Long id);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT s FROM Seat s WHERE s.id = :id")
    Optional<Seat> findByIdForUpdate(@Param("id") Long id);
}
