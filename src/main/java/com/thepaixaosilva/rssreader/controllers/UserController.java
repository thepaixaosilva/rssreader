package com.thepaixaosilva.rssreader.controllers;

import com.thepaixaosilva.rssreader.dto.UpdateUserRequest;
import com.thepaixaosilva.rssreader.dto.UserResponse;
import com.thepaixaosilva.rssreader.security.RateLimited;
import com.thepaixaosilva.rssreader.security.RateLimited.LimitType;
import com.thepaixaosilva.rssreader.services.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/me")
    @RateLimited
    public ResponseEntity<UserResponse> getMe(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userService.getUserProfile(userId));
    }

    @PutMapping("/me")
    @RateLimited
    public ResponseEntity<UserResponse> updateMe(
            @Valid @RequestBody UpdateUserRequest body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        return ResponseEntity.ok(userService.updateUser(userId, body));
    }

    @PutMapping("/me/password")
    @RateLimited
    public ResponseEntity<Void> updatePassword(
            @Valid @RequestBody UpdateUserRequest body,
            HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        userService.updatePassword(userId, body);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/me")
    @RateLimited
    public ResponseEntity<Void> deleteMe(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        if (userId == null)
            return ResponseEntity.status(401).build();
        userService.deleteUser(userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/check-username/{username}")
    @RateLimited(type = LimitType.PERMISSIVE)
    public ResponseEntity<Map<String, Boolean>> checkUsername(@PathVariable String username) {
        return ResponseEntity.ok(Map.of("available", !userService.usernameExists(username)));
    }

    @GetMapping("/check-email/{email}")
    @RateLimited(type = LimitType.PERMISSIVE)
    public ResponseEntity<Map<String, Boolean>> checkEmail(@PathVariable String email) {
        return ResponseEntity.ok(Map.of("available", !userService.emailExists(email)));
    }
}
