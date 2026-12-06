package com.lezki.activity_tracker.dto.request;

import com.lezki.activity_tracker.entity.MealType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

public record CreateMealLogRequest(
        @NotNull(message = "Meal type is required")
        MealType mealType,

        @NotBlank(message = "Food name is required")
        @Size(max = 150, message = "Food name must not exceed 150 characters")
        String foodName,

        @NotNull(message = "Calories are required")
        @Positive(message = "Calories must be positive")
        Integer calories,

        @NotNull(message = "Protein grams are required")
        @PositiveOrZero(message = "Protein grams must be zero or positive")
        Double proteinGrams,

        @NotNull(message = "Log date is required")
        LocalDate logDate
) {
}
