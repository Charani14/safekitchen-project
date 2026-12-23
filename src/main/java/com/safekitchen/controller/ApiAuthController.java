package com.safekitchen.controller;

import com.safekitchen.dto.LoginRequest;
import com.safekitchen.model.User;
import com.safekitchen.security.JwtUtil;
import com.safekitchen.service.UserService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

// REST login: send email + password, get JWT token back (use in Postman)
@RestController
@RequestMapping("/api/auth")
public class ApiAuthController {

    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;
    private final UserService userService;

    // Spring gives us these services
    public ApiAuthController(AuthenticationManager authenticationManager,
                             JwtUtil jwtUtil,
                             UserService userService) {
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
        this.userService = userService;
    }

    // POST /api/auth/login  -> returns {token, role}
    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest req) {
        try {
            // check email and password
            authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(req.getEmail(), req.getPassword()));
        } catch (AuthenticationException e) {
            // wrong credentials
            return ResponseEntity.status(401).body(Map.of("error", "Email or password is wrong"));
        }
        // create token with email and role
        User user = userService.findByEmail(req.getEmail());
        // manager and staff of an unapproved hotel cannot login
        String blocked = AuthController.loginBlockReason(user);
        if (blocked != null) {
            return ResponseEntity.status(403).body(Map.of("error", "Hotel is " + blocked + ". Login not allowed yet."));
        }
        String token = jwtUtil.generateToken(user.getEmail(), user.getRole().name());
        return ResponseEntity.ok(Map.of("token", token, "role", user.getRole().name()));
    }
}
