package com.hk.ticketbooking.app.dto;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EventResponseDto {

    private Long id;
    private String name;
    private String description;
    private String venue;
    private String city;
    private LocalDateTime eventDate;
    private int totalSeats;
    private int availableSeats;
}
