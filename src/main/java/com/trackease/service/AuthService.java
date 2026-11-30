
package com.trackease.service;

import com.trackease.dto.RegisterRequest;
import com.trackease.model.Role;
import com.trackease.model.User;
import com.trackease.repository.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public String registerCustomer(RegisterRequest request) {

        if (userRepository.existsByUsername(request.username())) {
            throw new IllegalArgumentException("Username already exists");
        }

        if (userRepository.existsByEmail(request.email())) {
            throw new IllegalArgumentException("Email already exists");
        }

        User user = new User();

        user.setUsername(request.username());
        user.setEmail(request.email());

        // Never store plain-text passwords
        user.setPassword(
                passwordEncoder.encode(request.password())
        );

        // Public registration always creates CUSTOMER accounts
        user.setRole(Role.CUSTOMER);

        user.setEnabled(true);

        userRepository.save(user);

        return "Customer registered successfully";
    }
}
