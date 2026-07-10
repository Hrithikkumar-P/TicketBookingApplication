package com.hk.ticketbooking.app.dto;

import com.hk.ticketbooking.app.validation.FutureByHours;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class EventRequestDto {

    @NotBlank
    @Size(min = 3, max = 100, message = "Event name should within 3 and 100 characters")
    private String name;

    @Size(max = 1000, message = "Description cannot exceed 1000 characters")
    private String description;

    @NotBlank
    @Size(min = 2, max = 100)
    private String venue;

    @NotBlank
    @Size(min = 2, max = 100, message = "City name should within 2 and 100 characters")
    private String city;

    @NotNull
    @FutureByHours(hours = 24)
    private LocalDateTime eventDate;
}
