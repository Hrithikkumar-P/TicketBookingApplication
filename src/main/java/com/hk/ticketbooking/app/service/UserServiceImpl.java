package com.hk.ticketbooking.app.service;

import com.hk.ticketbooking.app.dto.UserRequestDto;
import com.hk.ticketbooking.app.dto.UserResponseDto;
import com.hk.ticketbooking.app.exceptions.ResourceNotFoundException;
import com.hk.ticketbooking.app.mapper.UserMapper;
import com.hk.ticketbooking.app.model.User;
import com.hk.ticketbooking.app.repository.UserRepository;
import lombok.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
@Slf4j
public class UserServiceImpl implements UserService{

    private final UserMapper userMapper;
    private final UserRepository userRepository;

    @Override
    @Transactional
    public UserResponseDto create(UserRequestDto dto){
        User user = userMapper.toEntity(dto);

        userRepository.save(user);

        return userMapper.toResponseDto(user);
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDto getById(Long id){
        return userRepository.findById(id)
                .map(userMapper::toResponseDto)
                .orElseThrow(() -> new ResourceNotFoundException("No User found with the Id: " + id));
    }
}
