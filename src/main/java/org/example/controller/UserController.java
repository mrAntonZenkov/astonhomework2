package org.example.controller;

import org.example.dto.UserCreateRequest;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.service.UserService;

import java.util.List;

public class UserController {
    private final UserService service;

    public UserController(UserService service) { this.service = service; }

    public UserResponse create(UserCreateRequest req) {
        return service.create(req);
    }

    public UserResponse getById(Long id) {
        return service.getById(id);
    }

    public List<UserResponse> getAll() {
        return service.getAll();
    }

    public UserResponse update(UserUpdateRequest req) {
        return service.update(req);
    }

    public void delete(Long id) {
        service.delete(id);
    }
}
