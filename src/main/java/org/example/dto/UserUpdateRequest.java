package org.example.dto;

public record UserUpdateRequest(Long id, String name, String email, Integer age) {
}
