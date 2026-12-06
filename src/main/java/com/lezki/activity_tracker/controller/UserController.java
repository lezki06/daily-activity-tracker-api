package com.lezki.activity_tracker.controller;

import com.lezki.activity_tracker.dto.request.CreateUserRequest;
import com.lezki.activity_tracker.dto.request.UpdateUserGoalsRequest;
import com.lezki.activity_tracker.dto.response.UserResponse;
import com.lezki.activity_tracker.service.UserService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@RequiredArgsConstructor
@Tag(name = "Users", description = "User profile and daily goal management")
public class UserController {

    private final UserService userService;

    @PostMapping
    @Operation(summary = "Create a new user profile with daily calorie and step goals")
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        UserResponse response = userService.createUser(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get user profile by ID")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return ResponseEntity.ok(userService.getUserById(id));
    }

    @PatchMapping("/{id}/goals")
    @Operation(summary = "Update user's daily calorie and step goals")
    public ResponseEntity<UserResponse> updateUserGoals(
            @PathVariable Long id,
            @Valid @RequestBody UpdateUserGoalsRequest request
    ) {
        return ResponseEntity.ok(userService.updateUserGoals(id, request));
    }
}
