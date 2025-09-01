package com.congeplus.congesplus.controller;

import com.congeplus.congesplus.dto.ChangePasswordRequest;
import com.congeplus.congesplus.dto.AdminChangePasswordRequest;
import com.congeplus.congesplus.dto.UpdateProfileRequest;
import com.congeplus.congesplus.dto.UserProfileDTO;
import com.congeplus.congesplus.model.User;
import com.congeplus.congesplus.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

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

 @PostMapping("/admin/change-password")
    public ResponseEntity<?> changePassword(
            @RequestBody AdminChangePasswordRequest request) {

        User user = userRepository.findByEmail(request.getEmail())
        .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

        user.setPassword(passwordEncoder.encode(request.getNewPassword()));
        userRepository.save(user);
        return ResponseEntity.ok("Mot de passe mis à jour avec succès.");
    }


        @GetMapping("/profile")
    public ResponseEntity<UserProfileDTO> getCurrentUserInfo(@AuthenticationPrincipal UserDetails currentUser) {
        User user = userRepository.findByEmail(currentUser.getUsername())
                .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));
        return ResponseEntity.ok(new UserProfileDTO(user));
    }

    @PutMapping("/update-profile")
public ResponseEntity<?> updateProfile(@AuthenticationPrincipal UserDetails currentUser,
                                       @RequestBody UpdateProfileRequest request) {
    User user = userRepository.findByEmail(currentUser.getUsername())
            .orElseThrow(() -> new RuntimeException("Utilisateur non trouvé"));

    boolean updated = false;

    if (request.getEmail() != null && !request.getEmail().equals(user.getEmail())) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Cet email est déjà utilisé.");
        }
        user.setEmail(request.getEmail());
        updated = true;
    }

    if (request.getNom() != null && !request.getNom().equals(user.getNom())) {
        user.setNom(request.getNom());
        updated = true;
    }

    if (updated) {
        userRepository.save(user);
        return ResponseEntity.ok("Profil mis à jour avec succès.");
    } else {
        return ResponseEntity.badRequest().body("Aucun changement détecté.");
    }
}
}

