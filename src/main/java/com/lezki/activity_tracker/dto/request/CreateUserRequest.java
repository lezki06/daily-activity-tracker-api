package com.lezki.activity_tracker.dto.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
        @NotBlank(message = "Full name is required")
        @Size(max = 100, message = "Full name must not exceed 100 characters")
        String fullName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 150, message = "Email must not exceed 150 characters")
        String email,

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
