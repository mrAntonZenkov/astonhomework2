package org.example.service;

import org.example.dto.UserCreateRequest;
import org.example.dto.UserResponse;
import org.example.dto.UserUpdateRequest;
import org.example.entity.User;
import org.example.exception.UserNotFoundException;
import org.example.exception.ValidationException;
import org.example.mapper.UserMapper;
import org.example.repository.UserRepository;
import java.util.List;
import java.util.regex.Pattern;
import java.util.stream.Collectors;

public class UserService {
    private final UserRepository repository;
    private static final Pattern EMAIL_REGEX = Pattern.compile("^[\\w.-]+@[\\w.-]+\\.[a-z]{2,3}$");

    public UserService(UserRepository repository) { this.repository = repository; }

    public UserResponse create(UserCreateRequest req) {
        validate(req.email(), req.age());
        return UserMapper.toDto(repository.save(UserMapper.toEntity(req)));
    }

    public UserResponse getById(Long id) {
        User user = repository.findById(id);
        if (user == null) throw new UserNotFoundException(id);
        return UserMapper.toDto(user);
    }

    public List<UserResponse> getAll() {
        return repository.findAll().stream().map(UserMapper::toDto).collect(Collectors.toList());
    }

    public UserResponse update(UserUpdateRequest req) {
        User existing = repository.findById(req.id());
        if (existing == null) throw new UserNotFoundException(req.id());

        if (req.email() != null) validateEmail(req.email());
        if (req.age() != null) validateAge(req.age());

        UserMapper.mergeToEntity(req, existing);
        repository.update(existing);
        return UserMapper.toDto(existing);
    }

    public void delete(Long id) {
        if (repository.findById(id) == null) throw new UserNotFoundException(id);
        repository.delete(id);
    }

    private void validate(String email, int age) { validateEmail(email); validateAge(age); }
    private void validateEmail(String email) {
        if (!EMAIL_REGEX.matcher(email).matches()) throw new ValidationException("Некорректный email");
    }
    private void validateAge(int age) {
        if (age <= 0 || age > 150) throw new ValidationException("Возраст должен быть от 1 до 150");
    }
}
