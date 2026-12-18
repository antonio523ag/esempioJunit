package com.example.smartparking.mapper;

import com.example.smartparking.dto.user.UserResponse;
import com.example.smartparking.entity.User;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface UserMapper {

    @Mapping(target = "role", source = "role.name")
    UserResponse toResponse(User user);
}
