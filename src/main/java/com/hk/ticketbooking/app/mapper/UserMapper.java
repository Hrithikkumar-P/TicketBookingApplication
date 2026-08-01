package com.hk.ticketbooking.app.mapper;

import com.hk.ticketbooking.app.dto.UserRequestDto;
import com.hk.ticketbooking.app.dto.UserResponseDto;
import com.hk.ticketbooking.app.model.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "id", ignore = true)
    User toEntity(UserRequestDto dto);

    UserResponseDto toResponseDto(User user);

    @Mapping(target = "id", ignore = true)
    void updateEntityFromDto(UserRequestDto dto, @MappingTarget User entity);
}
