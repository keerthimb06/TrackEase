
package com.trackease.config;

import com.trackease.model.Role;
import com.trackease.model.User;
import com.trackease.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class DeliveryUserInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DeliveryUserInitializer(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {

        String username = System.getenv("TRACKEASE_DELIVERY_USERNAME");
        String email = System.getenv("TRACKEASE_DELIVERY_EMAIL");
        String password = System.getenv("TRACKEASE_DELIVERY_PASSWORD");
        String deliveryId = System.getenv("TRACKEASE_DELIVERY_ID");

        if (username == null || username.isBlank()
                || email == null || email.isBlank()
                || password == null || password.isBlank()
                || deliveryId == null || deliveryId.isBlank()) {

            System.out.println(
                    "Delivery initialization skipped: environment variables not configured."
            );
            return;
        }

        if (password.length() < 12 || password.length() > 72) {
            System.out.println(
                    "Delivery initialization skipped: password must contain 12 to 72 characters."
            );
            return;
        }

        if (userRepository.existsByUsername(username)
                || userRepository.existsByEmail(email)) {

            System.out.println(
                    "Delivery initialization skipped: username or email already exists."
            );
            return;
        }

        User deliveryUser = new User();

        deliveryUser.setUsername(username);
        deliveryUser.setEmail(email);
        deliveryUser.setPassword(passwordEncoder.encode(password));
        deliveryUser.setRole(Role.DELIVERY_PERSON);
        deliveryUser.setDeliveryPersonId(deliveryId);
        deliveryUser.setEnabled(true);

        userRepository.save(deliveryUser);

        System.out.println(
                "Delivery personnel account created successfully."
        );
    }
}
