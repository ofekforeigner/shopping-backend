package com.shoppingApp.shoppingApp.controllers;

import com.shoppingApp.shoppingApp.DTO.AuthResponse;
import com.shoppingApp.shoppingApp.DTO.UserResponse;
import com.shoppingApp.shoppingApp.DTO.UserUpdateRequest;
import com.shoppingApp.shoppingApp.entities.User;
import com.shoppingApp.shoppingApp.security.JwtService;
import com.shoppingApp.shoppingApp.services.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "http://localhost:5173")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtService jwtService;

    public UserController(UserService userService, JwtService jwtService) {
        this.userService = userService;
        this.jwtService = jwtService;
    }

    // Register
    @PostMapping("/register")
    public ResponseEntity<UserResponse> register(@RequestBody User user) {
        User registeredUser = userService.registerUser(user);

        UserResponse response = mapToUserResponse(registeredUser);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // Login
    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@RequestBody User user) {
        User loggedInUser = userService.loginUser(user.getEmail(), user.getPassword());

        String token = jwtService.generateToken(loggedInUser);

        UserResponse userResponse = mapToUserResponse(loggedInUser);

        AuthResponse response = new AuthResponse(token, userResponse);

        return ResponseEntity.ok(response);
    }

    private UserResponse mapToUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getCountry(),
                user.getCity()
        );
    }

    @GetMapping("/me")
    public ResponseEntity<UserResponse> getCurrentUser() {

        User user = getAuthenticatedUser();

        return ResponseEntity.ok(toUserResponse(user));
    }

    @PutMapping("/me")
    public ResponseEntity<UserResponse> updateCurrentUser(
            @RequestBody UserUpdateRequest request) {

        User authenticatedUser = getAuthenticatedUser();

        User userToUpdate = new User();

        userToUpdate.setId(authenticatedUser.getId());
        userToUpdate.setFirstName(request.firstName());
        userToUpdate.setLastName(request.lastName());
        userToUpdate.setEmail(request.email());
        userToUpdate.setPhone(request.phone());
        userToUpdate.setCountry(request.country());
        userToUpdate.setCity(request.city());

        User updatedUser = userService.updateUser(userToUpdate);

        return ResponseEntity.ok(toUserResponse(updatedUser));
    }

    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteCurrentUser() {

        User user = getAuthenticatedUser();

        userService.deleteUser(user.getId());

        return ResponseEntity.noContent().build();
    }

    private User getAuthenticatedUser() {

        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        return (User) authentication.getPrincipal();
    }

    private UserResponse toUserResponse(User user) {

        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhone(),
                user.getCountry(),
                user.getCity()
        );
    }
}
