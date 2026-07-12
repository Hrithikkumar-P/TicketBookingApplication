package com.hk.ticketbooking.app.dto;

import java.time.LocalDateTime;

public record EventSummaryDto(Long id, String name, String city, LocalDateTime eventDate) {

}
