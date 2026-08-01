package com.hk.ticketbooking.app.repository;

import com.hk.ticketbooking.app.dto.EventSummaryDto;
import com.hk.ticketbooking.app.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    // Another way to eliminate N+1 problem using Entity Graph Annotation
//    @EntityGraph(attributePaths = "seats")
//    @Override
//    List<Event> findAll();
    @Query("SELECT DISTINCT e FROM Event e LEFT JOIN FETCH e.seats")
    List<Event> findAllWithSeats();

    @Query("SELECT e from Event e WHERE LOWER(e.venue) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Event> searchByVenueKeyword(@Param("keyword") String keyword);

    @Query("SELECT e FROM Event e WHERE e.eventDate BETWEEN :from AND :to ORDER BY e.eventDate ASC")
    List<Event> findUpcomingBetween(@Param("from") LocalDateTime from, @Param("to") LocalDateTime to);

    @Query("SELECT new com.hk.ticketbooking.app.dto.EventSummaryDto(e.id, e.name, e.city, e.eventDate) FROM Event e")
    List<EventSummaryDto> findAllSummaries();
}
