package com.congeplus.congesplus.controller;

import com.congeplus.congesplus.dto.AssignManagerRequest;
import com.congeplus.congesplus.dto.LoginRequest;
import com.congeplus.congesplus.dto.RegisterRequest;
import com.congeplus.congesplus.model.Categorie;
import com.congeplus.congesplus.model.Gender;
import com.congeplus.congesplus.model.Role;
import com.congeplus.congesplus.model.Solde;
import com.congeplus.congesplus.model.SoldeId;
import com.congeplus.congesplus.model.User;
import com.congeplus.congesplus.repository.CategorieRepository;
import com.congeplus.congesplus.repository.SoldeRepository;
import com.congeplus.congesplus.repository.UserRepository;
import com.congeplus.congesplus.security.JWTUtil;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SoldeRepository soldeRepository;

    @Autowired
    private CategorieRepository categorieRepository;

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private JWTUtil jwtUtil;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        if (userRepository.findByEmail(request.getEmail()).isPresent()) {
            return ResponseEntity.badRequest().body("Email already in use");
        }

        User user = User.builder()
                .nom(request.getNom())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .role(request.getRole()) 
                .account_status(true)
                .user_status(false)
                .gender(request.getGender())
                .build();

        userRepository.save(user);
        soldeInitializer(user);
        return ResponseEntity.ok("User registered successfully");
    }


    private void soldeInitializer(User user) {
        List<Categorie> categories = categorieRepository.findAll();

        for (Categorie category : categories) {
            float initialBalance = calculateInitialBalance(user, category);
            
            Solde solde = new Solde();
            SoldeId soldeId = new SoldeId(user.getId(), category.getId());

            solde.setId(soldeId);
            solde.setUser(user);
            solde.setCategorie(category);
            solde.setSolde((int) initialBalance); 

            soldeRepository.save(solde);
        }
}

    private float calculateInitialBalance(User user, Categorie category) {
    String name = category.getNom(); 

    if (user.getGender() == Gender.F && name.equals("Congé paternité")) {
        return 0;
    }
    if (user.getGender() == Gender.H && name.equals("Congé maternité")) {
        return 0;
    }
    return category.getMaxJours(); 
    }


    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(
                        request.getEmail(), request.getPassword()));

        var user = userRepository.findByEmail(request.getEmail()).get();
        String token = jwtUtil.generateToken(user.getUsername());

        return ResponseEntity.ok(token);
    }

    @PostMapping("/assign-manager")
    public ResponseEntity<String> assignManager(@RequestBody AssignManagerRequest request) {
    Optional<User> optionalManager = userRepository.findByEmail(request.getManagerEmail());
    if (optionalManager.isEmpty()) {
        return ResponseEntity.badRequest().body("Manager not found");
    }

    Optional<User> optionalEmployee = userRepository.findByEmail(request.getEmployeeEmail());
    if (optionalEmployee.isEmpty()) {
        return ResponseEntity.badRequest().body("Employee not found");
    }

    User manager = optionalManager.get();

    User employee = optionalEmployee.get();


    if (manager.getRole() != Role.MANAGER) {
         return ResponseEntity.badRequest().body("User is not a manager");
    }


    employee.setManager(manager);
    userRepository.save(employee);

    return ResponseEntity.ok("Manager assigned successfully.");
    }
}

