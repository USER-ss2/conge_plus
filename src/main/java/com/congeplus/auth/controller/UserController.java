package com.congeplus.auth.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.congeplus.auth.dto.request.ChangePasswordRequest;
import com.congeplus.auth.entities.User;
import com.congeplus.auth.repository.UserRepository;

@RestController
@RequestMapping("api/v1/user")

public class UserController {

    @PostMapping("/testUser")
    public ResponseEntity<String> seyHello() {
        return ResponseEntity.ok("Hello from User Controller!");
    }

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/change-password")
    public ResponseEntity<?> changePassword(@AuthenticationPrincipal UserDetails currentUser,
                                            @RequestBody ChangePasswordRequest request) {

        User user = userRepository.findByEmail(currentUser.getUsername()).orElseThrow();

        if (!passwordEncoder.matches(request.getOldPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body("Ancien mot de passe incorrect.");
        }

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return ResponseEntity.ok("Mot de passe mis à jour avec succès.");
    }
}
