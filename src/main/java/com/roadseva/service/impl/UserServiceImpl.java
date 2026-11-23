
package com.roadseva.service.impl;

import java.util.List;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.roadseva.entity.User;
import com.roadseva.repository.UserRepository;
import com.roadseva.service.UserService;

@Service
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserServiceImpl(
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    // Register a normal citizen
    @Override
    public User createUser(User user) {

        if (userRepository.existsByEmail(user.getEmail())) {
            throw new RuntimeException("Email already registered");
        }

        if (userRepository.existsByMobile(user.getMobile())) {
            throw new RuntimeException("Mobile number already registered");
        }

        user.setPasswordHash(
            passwordEncoder.encode(user.getPasswordHash())
        );

        user.setRole("CITIZEN");
        user.setAccountStatus("ACTIVE");

        return userRepository.save(user);
    }

    // Get all users
    @Override
    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    // Get user by ID
    @Override
    public User getUserById(Long userId) {
        return userRepository.findById(userId)
            .orElseThrow(() ->
                new RuntimeException("User not found: " + userId));
    }

    // Login
    @Override
    public User login(String email, String password) {

        User user = userRepository.findByEmail(email)
            .orElseThrow(() ->
                new RuntimeException("Invalid email or password"));

        if (!passwordEncoder.matches(
                password, user.getPasswordHash())) {
            throw new RuntimeException("Invalid email or password");
        }

        if (!"ACTIVE".equals(user.getAccountStatus())) {
            throw new RuntimeException("Account is not active");
        }

        return user;
    }
}
