package com.lezki.activity_tracker.dto.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record UpdateUserGoalsRequest(
        @NotNull(message = "Daily calorie goal is required")
        @Min(value = 500, message = "Daily calorie goal must be at least 500")
        @Max(value = 10000, message = "Daily calorie goal must not exceed 10000")
        Integer dailyCalorieGoal,

        @NotNull(message = "Daily step goal is required")
        @Min(value = 1000, message = "Daily step goal must be at least 1000")
        @Max(value = 100000, message = "Daily step goal must not exceed 100000")
        Integer dailyStepGoal
) {
}
