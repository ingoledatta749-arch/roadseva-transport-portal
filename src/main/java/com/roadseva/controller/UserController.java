
package com.roadseva.controller;

import java.util.List;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.roadseva.dto.UserResponse;
import com.roadseva.entity.User;
import com.roadseva.service.UserService;
import com.roadseva.dto.LoginRequest;
import com.roadseva.dto.AuthResponse;
import com.roadseva.security.JwtService;

@RestController
@RequestMapping("/api/users")
public class UserController {
	private final JwtService jwtService;
    private final UserService userService;
    

    
    public UserController(UserService userService, JwtService jwtService) {
        this.jwtService = jwtService;
		this.userService = userService;
    }

    private UserResponse convertToResponse(User user) {
        return new UserResponse(
            user.getUserId(),
            user.getFullName(),
            user.getEmail(),
            user.getMobile(),
            user.getRole(),
            user.getAccountStatus(),
            user.getCreatedAt()
        );
    }

    @PostMapping
    public ResponseEntity<UserResponse> createUser(
            @RequestBody User user) {

        User savedUser = userService.createUser(user);

        return new ResponseEntity<>(
            convertToResponse(savedUser),
            HttpStatus.CREATED
        );
    }
    
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @RequestBody LoginRequest request) {

        User user = userService.login(
            request.getEmail(),
            request.getPassword()
        );

        String token = jwtService.generateToken(user.getEmail());

        AuthResponse response = new AuthResponse(
            token,
            convertToResponse(user)
        );

        return ResponseEntity.ok(response);
    }

    @GetMapping
    public ResponseEntity<List<UserResponse>> getAllUsers() {

        List<UserResponse> users = userService.getAllUsers()
            .stream()
            .map(this::convertToResponse)
            .toList();

        return ResponseEntity.ok(users);
    }

    @GetMapping("/{userId}")
    public ResponseEntity<UserResponse> getUserById(
            @PathVariable Long userId) {

        User user = userService.getUserById(userId);

        return ResponseEntity.ok(convertToResponse(user));
    }
}
