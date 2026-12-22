package com.remon.medbook.controller;

import com.remon.medbook.dto.RegisterRequest;
import com.remon.medbook.dto.UserResponse;
import com.remon.medbook.entity.User;
import com.remon.medbook.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @PostMapping
    public ResponseEntity<UserResponse> register(@Valid @RequestBody RegisterRequest request) {
        User saved = userService.register(
                request.fullName(),
                request.email(),
                request.password(),
                request.phone()
               // request.role()
        );

        UserResponse response = toResponse(saved);
        return ResponseEntity
                .created(URI.create("/api/users/" + saved.getId()))
                .body(response); // 201 Created
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable Long id) {
        User user = userService.getById(id);
        return ResponseEntity.ok(toResponse(user)); // 200 OK
    }

    private UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getRole()
        );
    }
}