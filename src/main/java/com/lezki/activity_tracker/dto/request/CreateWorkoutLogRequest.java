package com.lezki.activity_tracker.dto.request;

import com.lezki.activity_tracker.entity.ActivityType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.time.LocalDate;

public record CreateWorkoutLogRequest(
        @NotNull(message = "Activity type is required")
        ActivityType activityType,

        @NotNull(message = "Duration minutes are required")
        @Positive(message = "Duration minutes must be positive")
        Integer durationMinutes,

        @NotNull(message = "Steps count is required")
        @PositiveOrZero(message = "Steps count must be zero or positive")
        Integer stepsCount,

        @NotNull(message = "Calories burned are required")
        @Positive(message = "Calories burned must be positive")
        Integer caloriesBurned,

        @NotNull(message = "Log date is required")
        LocalDate logDate
) {
}
