package ru.ssau.web.controllers;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;
import ru.ssau.web.dto.userdto.*;
import ru.ssau.web.entity.User;
import ru.ssau.web.repository.UserRepository;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:4200")
public class UserController {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserController(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    private UserResponseDto toResponseDto(User user) {
        return new UserResponseDto(user.getId(), user.getUsername(), user.getEmail(), user.getCreatedAt());
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponseDto> getUser(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(this::toResponseDto)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserResponseDto> updateUser(@PathVariable Long id, @RequestBody UserRequestDto request) {
        return userRepository.findById(id)
                .map(user -> {
                    if (request.getUsername() != null) user.setUsername(request.getUsername());
                    if (request.getEmail() != null) user.setEmail(request.getEmail());
                    if (request.getPassword() != null) user.setPasswordHash(passwordEncoder.encode(request.getPassword()));
                    return ResponseEntity.ok(toResponseDto(userRepository.save(user)));
                })
                .orElse(ResponseEntity.notFound().build());
    }
}