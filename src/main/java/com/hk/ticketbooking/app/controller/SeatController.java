package com.hk.ticketbooking.app.controller;

import com.hk.ticketbooking.app.dto.SeatRequestDto;
import com.hk.ticketbooking.app.dto.SeatResponseDto;
import com.hk.ticketbooking.app.service.SeatService;
import jakarta.validation.Valid;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/seats")
public class SeatController {

    private final SeatService seatService;

    @PostMapping
    public ResponseEntity<SeatResponseDto> create(@Valid @RequestBody SeatRequestDto dto){
        return ResponseEntity.status(HttpStatus.CREATED).body(seatService.create(dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<SeatResponseDto> getById(@PathVariable Long id){
        return ResponseEntity.ok(seatService.getById(id));
    }

    @GetMapping
    public ResponseEntity<List<SeatResponseDto>> getByEventId(@RequestParam Long eventId){
        return ResponseEntity.ok(seatService.getByEventId(eventId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<SeatResponseDto> update(@PathVariable Long id , @Valid @RequestBody SeatRequestDto dto){
        return ResponseEntity.ok(seatService.update(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id){
        seatService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
