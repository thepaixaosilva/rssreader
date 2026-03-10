package com.thepaixaosilva.rssreader.services;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.thepaixaosilva.rssreader.dto.UpdateUserRequest;
import com.thepaixaosilva.rssreader.dto.UserResponse;
import com.thepaixaosilva.rssreader.models.User;
import com.thepaixaosilva.rssreader.repositories.UserRepository;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User findById(Long id) {
        User user = userRepository.findById(id).orElse(null);

        if (user == null) {
            throw new RuntimeException("Usuário não encontrado");
        }

        return user;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public UserResponse getUserProfile(long id) {
        User user = findById(id);
        if (user == null) {
            return null;
        }
        return user.toResponse();
    }

    public boolean usernameExists(String username) {
        return userRepository.existsByUsername(username);
    }

    public boolean emailExists(String email) {
        return userRepository.existsByEmail(email);
    }

    public UserResponse updateUser(long id, UpdateUserRequest userRequest) {
        User user = findById(id);
        if (user == null) {
            return null;
        }

        if (this.usernameExists(userRequest.getUsername()) && !user.getUsername().equals(userRequest.getUsername())) {
            throw new IllegalArgumentException("Username já está em uso");
        }

        if (this.emailExists(userRequest.getEmail()) && !user.getEmail().equals(userRequest.getEmail())) {
            throw new IllegalArgumentException("Email já está em uso");
        }

        user.setUsername(userRequest.getUsername());
        user.setEmail(userRequest.getEmail());
        return userRepository.save(user).toResponse();
    }

    public User updatePassword(long id, UpdateUserRequest userRequest) {
        User user = findById(id);
        if (user == null) {
            return null;
        }

        if (!passwordEncoder.matches(userRequest.getCurrentPassword(), user.getPassword())) {
            throw new IllegalArgumentException("Senha atual incorreta");
        }

        user.setPassword(passwordEncoder.encode(userRequest.getNewPassword()));
        return userRepository.save(user);
    }

    public void deleteUser(Long id) {
        User user = findById(id);

        if (user == null) {
            throw new RuntimeException("Usuário não encontrado");
        }

        userRepository.delete(user);
    }

}
