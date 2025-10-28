package com.backend.user.registration.controller;

import com.backend.user.registration.dto.UserRegistrationRequest;
import com.backend.user.registration.dto.UserRegistrationResponse;
import com.backend.user.registration.service.UserRegistrationService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/registration")
public class UserRegistrationController {
    private final UserRegistrationService userService;

    public UserRegistrationController(UserRegistrationService userService) {
        this.userService = userService;
    }

    /**
     * Registers a new user. Responds with 201 on success.
     * The response intentionally avoids returning sensitive fields.
     */
    @PostMapping("/register")
    public ResponseEntity<UserRegistrationResponse> register(@Valid @RequestBody UserRegistrationRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(userService.register(request));
    }
}
