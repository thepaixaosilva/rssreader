package com.thepaixaosilva.rssreader.controllers;

import com.thepaixaosilva.rssreader.dto.LoginRequest;
import com.thepaixaosilva.rssreader.dto.RegisterRequest;
import com.thepaixaosilva.rssreader.security.RateLimited;
import com.thepaixaosilva.rssreader.security.RateLimited.LimitType;
import com.thepaixaosilva.rssreader.services.AuthService;
import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @RateLimited(type = LimitType.STRICT)
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        return ResponseEntity.status(201).body(authService.register(request));
    }

    @PostMapping("/login")
    @RateLimited(type = LimitType.STRICT)
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }
}
