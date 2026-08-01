package com.hk.ticketbooking.app.service;


import com.hk.ticketbooking.app.dto.UserRequestDto;
import com.hk.ticketbooking.app.dto.UserResponseDto;

public interface UserService {

    UserResponseDto create(UserRequestDto dto);
    UserResponseDto getById(Long id);
}
