package com.congeplus.congesplus.config;
import com.congeplus.congesplus.repository.*;
import com.congeplus.congesplus.model.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.security.crypto.password.PasswordEncoder;

@Component
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public DataInitializer(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
public void run(String... args) {
        if (userRepository.findByEmail("admin@congeplus.com").isEmpty()) {
            User admin = User.builder()
                    .nom("Admin")
                    .email("admin@congeplus.com")
                    .password(passwordEncoder.encode("admin123"))
                    .role(Role.ADMIN)
                    .account_status(true)
                    .user_status(false)
                    .build();

            userRepository.save(admin);
            System.out.println("Admin created: admin@congeplus.com / admin123");
        }
    }
}

