package com.backend.user.registration.service;

import com.backend.user.registration.dto.UserRegistrationRequest;
import com.backend.user.registration.dto.UserRegistrationResponse;
import com.backend.user.registration.entity.User;
import com.backend.user.registration.repository.UserRepository;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class UserRegistrationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserRegistrationService(UserRepository userRepository,
                       PasswordEncoder passwordEncoder ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public UserRegistrationResponse register(UserRegistrationRequest dto) {
        // Basic uniqueness checks (fast fail)
        if (userRepository.existsByEmail(dto.getEmail())) {
            throw new IllegalArgumentException("Email already in use");
        }
        if (userRepository.existsByUsername(dto.getUsername())) {
            throw new IllegalArgumentException("Username already in use");
        }

        // Hash password
        String hashed = passwordEncoder.encode(dto.getPassword());

        User user = new User();
        user.setUsername(dto.getUsername());
        user.setEmail(dto.getEmail().toLowerCase().trim());
        user.setPasswordHash(hashed);
        user.setEmailVerified(false);

        try {
            User newUser = userRepository.save(user);
            UserRegistrationResponse userRegistrationResponse = new UserRegistrationResponse();
            userRegistrationResponse.setEmail(newUser.getEmail());
            userRegistrationResponse.setId(newUser.getId());
            userRegistrationResponse.setUsername(newUser.getUsername());

            return userRegistrationResponse;
        } catch (DataIntegrityViolationException ex) {
            // DB-level unique constraint protection for race conditions
            throw new IllegalStateException("User could not be created due to duplicate data", ex);
        }
    }
}
