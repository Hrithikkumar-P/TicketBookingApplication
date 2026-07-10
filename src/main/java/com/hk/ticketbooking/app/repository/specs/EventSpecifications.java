package com.hk.ticketbooking.app.repository.specs;

import com.hk.ticketbooking.app.model.Event;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;

public class EventSpecifications {

    public static Specification<Event> hasCity(String city){
        return ((root, query, criteriaBuilder) ->
                city == null ? null : criteriaBuilder.equal(criteriaBuilder.lower(root.get("city")),city.toLowerCase()));
    }

    public static Specification<Event> eventDateFrom(LocalDateTime from){
        return ((root, query, criteriaBuilder) ->
                from == null ? null : criteriaBuilder.greaterThanOrEqualTo(root.get("eventDate"),from));
    }

    public static Specification<Event> eventDateTo(LocalDateTime to){
        return ((root, query, criteriaBuilder) ->
                to == null ? null : criteriaBuilder.lessThanOrEqualTo(root.get("eventDate"),to));
    }
}
