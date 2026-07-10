package com.hk.ticketbooking.app.model;

import com.hk.ticketbooking.app.model.enums.SeatStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;

@Entity
@Table(name = "seats",schema = "main")
@Setter @Getter @NoArgsConstructor @AllArgsConstructor @Builder
public class Seat {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    @Column(name = "seat_number")
    private String seatNumber;

    @NotNull
    @Enumerated(EnumType.STRING)
    private SeatStatus status;

    @NotNull
    @DecimalMin("0.0")
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "event_id", nullable = false)
    private Event event;

    @OneToOne(mappedBy = "seat")
    private  Booking booking;

}
