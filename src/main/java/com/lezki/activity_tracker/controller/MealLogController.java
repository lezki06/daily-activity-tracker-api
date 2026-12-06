package com.lezki.activity_tracker.controller;

import com.lezki.activity_tracker.dto.request.CreateMealLogRequest;
import com.lezki.activity_tracker.dto.response.MealLogResponse;
import com.lezki.activity_tracker.service.MealLogService;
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
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/users/{userId}/meals")
@RequiredArgsConstructor
@Tag(name = "Meal Logs", description = "Track daily meals and calorie intake")
public class MealLogController {

    private final MealLogService mealLogService;

    @PostMapping
    @Operation(summary = "Log a new meal for a user")
    public ResponseEntity<MealLogResponse> addMealLog(
            @PathVariable Long userId,
            @Valid @RequestBody CreateMealLogRequest request
    ) {
        MealLogResponse response = mealLogService.addMealLog(userId, request);
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    @Operation(summary = "List meals for a user with optional date filter and pagination")
    public ResponseEntity<Page<MealLogResponse>> getMealsByUser(
            @PathVariable Long userId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @ParameterObject @PageableDefault(size = 10, sort = "logDate", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return ResponseEntity.ok(mealLogService.getMealsByUser(userId, date, pageable));
    }
}
