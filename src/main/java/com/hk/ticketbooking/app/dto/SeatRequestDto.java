package com.hk.ticketbooking.app.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.*;

import java.math.BigDecimal;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeatRequestDto {

    @NotBlank
    @Size(max = 10, message = "Seat number cannot exceed 10 characters")
    private String seatNumber;

    @NotNull
    @DecimalMin(value = "0.0", inclusive = false, message = "Price cannot be negative")
    private BigDecimal price;

    @NotNull(message = "Event ID is required")
    private Long eventId;

}
