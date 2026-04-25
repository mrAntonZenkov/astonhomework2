package org.example.mapper;

import org.example.dto.UserCreateRequest;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.entity.User;

public class UserMapper {

    public static User toEntity(UserCreateRequest req) {
        return new User(req.name(), req.email(), req.age());
    }

    public static void mergeToEntity(UserUpdateRequest req, User target) {
        if (req.name() != null) target.setName(req.name());
        if (req.email() != null) target.setEmail(req.email());
        if (req.age() != null) target.setAge(req.age());
    }

    public static UserResponse toDto(User entity) {
        return new UserResponse(entity.getId(),
                entity.getName(),
                entity.getEmail(),
                entity.getAge(),
                entity.getCreatedAt());
    }
}
