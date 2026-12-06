package com.lezki.activity_tracker.dto.response;

import com.lezki.activity_tracker.entity.MealType;

import java.time.LocalDate;

public record MealLogResponse(
        Long id,
        Long userId,
        MealType mealType,
        String foodName,
        Integer calories,
        Double proteinGrams,
        LocalDate logDate
) {
}
