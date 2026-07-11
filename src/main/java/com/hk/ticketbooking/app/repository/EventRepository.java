package com.hk.ticketbooking.app.repository;

import com.hk.ticketbooking.app.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface EventRepository extends JpaRepository<Event, Long>, JpaSpecificationExecutor<Event> {

    // Another way to eliminate N+1 problem using Entity Graph Annotation
//    @EntityGraph(attributePaths = "seats")
//    @Override
//    List<Event> findAll();
    @Query("SELECT DISTINCT e FROM Event e LEFT JOIN FETCH e.seats")
    List<Event> findAllWithSeats();

}
