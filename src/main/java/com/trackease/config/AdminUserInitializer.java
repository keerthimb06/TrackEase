
package com.trackease.config;

import com.trackease.model.Role;
import com.trackease.model.User;
import com.trackease.repository.UserRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class AdminUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AdminUserInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String username = System.getenv("TRACKEASE_ADMIN_USERNAME");
        String email = System.getenv("TRACKEASE_ADMIN_EMAIL");
        String password = System.getenv("TRACKEASE_ADMIN_PASSWORD");

        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()) {

            System.out.println(
                    "Admin initialization skipped: environment variables not configured."
            );
            return;
        }

        if (password.length() < 12 || password.length() > 72) {
            System.out.println(
                    "Admin initialization skipped: password must contain 12 to 72 characters."
            );
            return;
        }

        if (userRepository.existsByUsername(username)
                || userRepository.existsByEmail(email)) {

            System.out.println(
                    "Admin initialization skipped: username or email already exists."
            );
            return;
        }

        User admin = new User();

        admin.setUsername(username);
        admin.setEmail(email);
        admin.setPassword(passwordEncoder.encode(password));
        admin.setRole(Role.ADMIN);
        admin.setEnabled(true);

        userRepository.save(admin);

        System.out.println("Administrator account created successfully.");
    }
}
