package com.klu.auth.controller;

import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.klu.auth.entity.User;
import com.klu.auth.service.AuthService;
import com.klu.auth.util.JwtUtil;

@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthController(AuthService authService,
                          PasswordEncoder passwordEncoder,
                          JwtUtil jwtUtil) {
        this.authService = authService;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody User user) {

        try {
            User savedUser = authService.register(user);

            savedUser.setPassword(null);

            return ResponseEntity.ok(savedUser);

        } catch (RuntimeException e) {

            return ResponseEntity.badRequest()
                    .body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody User user) {

        try {
            User existingUser =
                    authService.findByUsername(user.getUsername());

            if (!passwordEncoder.matches(
                    user.getPassword(),
                    existingUser.getPassword())) {

                return ResponseEntity.status(401)
                        .body(Map.of("error", "Invalid username or password"));
            }

            String token =
                    jwtUtil.generateToken(existingUser.getUsername());

            return ResponseEntity.ok(
                    Map.of(
                            "message", "Login successful",
                            "token", token,
                            "username", existingUser.getUsername(),
                            "role", existingUser.getRole()
                    )
            );

        } catch (RuntimeException e) {

            return ResponseEntity.status(401)
                    .body(Map.of("error", "Invalid username or password"));
        }
    }
}