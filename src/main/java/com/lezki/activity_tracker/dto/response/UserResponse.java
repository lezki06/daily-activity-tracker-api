package com.lezki.activity_tracker.dto.response;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String fullName,
        String email,
        Integer dailyCalorieGoal,
        Integer dailyStepGoal,
        LocalDateTime createdAt
) {
}
