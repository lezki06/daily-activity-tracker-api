package com.lezki.activity_tracker.controller;

import com.lezki.activity_tracker.dto.request.CreateWorkoutLogRequest;
import com.lezki.activity_tracker.dto.response.WorkoutLogResponse;
import com.lezki.activity_tracker.service.WorkoutLogService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Workout Logs", description = "Track physical activities, steps, and calories burned")
public class WorkoutLogController {

    private final WorkoutLogService workoutLogService;

    @PostMapping("/users/{userId}/workouts")
    @Operation(summary = "Log a new workout for a user")
    public ResponseEntity<WorkoutLogResponse> addWorkoutLog(
            @PathVariable Long userId,
            @Valid @RequestBody CreateWorkoutLogRequest request
    ) {
        WorkoutLogResponse response = workoutLogService.addWorkoutLog(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping("/users/{userId}/workouts")
    @Operation(summary = "List workouts for a user with optional date filter and pagination")
    public ResponseEntity<Page<WorkoutLogResponse>> getWorkoutsByUser(
            @PathVariable Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @ParameterObject @PageableDefault(size = 10, sort = "logDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(workoutLogService.getWorkoutsByUser(userId, date, pageable));
    }

    @DeleteMapping("/workouts/{workoutId}")
    @Operation(summary = "Delete a workout log by ID")
    public ResponseEntity<Void> deleteWorkoutLog(@PathVariable Long workoutId) {
        workoutLogService.deleteWorkoutLog(workoutId);
        return ResponseEntity.noContent().build();
    }
}
