package com.examly.springapp.controller;

import com.examly.springapp.dto.AuthResponse;
import com.examly.springapp.dto.LoginRequest;
import com.examly.springapp.model.User;
import com.examly.springapp.repository.UserRepository;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/signup")
    public ResponseEntity<?> signup(@Valid @RequestBody LoginRequest request) {
        if (userRepository.existsByUsername(request.getUsername())) {
            return ResponseEntity.badRequest().body("Username already exists");
        }

        User user = new User();
        user.setUsername(request.getUsername());
        user.setPassword(passwordEncoder.encode(request.getPassword()));
        user.setRole("ADMIN".equals(request.getRole()) ? User.Role.ADMIN : User.Role.USER);

        userRepository.save(user);
        return ResponseEntity.ok(new AuthResponse(user.getUsername(), user.getRole().toString(), "User registered successfully"));
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpSession session) {
        // Default admin/user accounts for testing
        if ("admin".equals(request.getUsername()) && "admin123".equals(request.getPassword())) {
            session.setAttribute("username", "admin");
            session.setAttribute("role", "ADMIN");
            return ResponseEntity.ok(new AuthResponse("admin", "ADMIN", "Login successful"));
        }
        
        if ("user".equals(request.getUsername()) && "user123".equals(request.getPassword())) {
            session.setAttribute("username", "user");
            session.setAttribute("role", "USER");
            return ResponseEntity.ok(new AuthResponse("user", "USER", "Login successful"));
        }
        
        User user = userRepository.findByUsername(request.getUsername()).orElse(null);
        
        if (user == null || !passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            return ResponseEntity.badRequest().body("Invalid credentials");
        }

        session.setAttribute("username", user.getUsername());
        session.setAttribute("role", user.getRole().toString());
        
        return ResponseEntity.ok(new AuthResponse(user.getUsername(), user.getRole().toString(), "Login successful"));
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
        session.invalidate();
        return ResponseEntity.ok("Logged out successfully");
    }

    @GetMapping("/me")
    public ResponseEntity<?> getCurrentUser(HttpSession session) {
        String username = (String) session.getAttribute("username");
        String role = (String) session.getAttribute("role");
        
        if (username == null) {
            return ResponseEntity.status(401).body("Not authenticated");
        }
        
        return ResponseEntity.ok(new AuthResponse(username, role, "Current user"));
    }
}