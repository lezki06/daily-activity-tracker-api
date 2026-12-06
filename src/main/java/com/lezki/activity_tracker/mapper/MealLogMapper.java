package com.lezki.activity_tracker.mapper;

import com.lezki.activity_tracker.dto.request.CreateMealLogRequest;
import com.lezki.activity_tracker.dto.response.MealLogResponse;
import com.lezki.activity_tracker.entity.MealLog;
import com.lezki.activity_tracker.entity.User;
import org.springframework.stereotype.Component;

@Component
public class MealLogMapper {

    public MealLog toEntity(CreateMealLogRequest request, User user) {
        return MealLog.builder()
                .user(user)
                .mealType(request.mealType())
                .foodName(request.foodName().trim())
                .calories(request.calories())
                .proteinGrams(request.proteinGrams())
                .logDate(request.logDate())
                .build();
    }

    public MealLogResponse toResponse(MealLog mealLog) {
        return new MealLogResponse(
                mealLog.getId(),
                mealLog.getUser().getId(),
                mealLog.getMealType(),
                mealLog.getFoodName(),
                mealLog.getCalories(),
                mealLog.getProteinGrams(),
                mealLog.getLogDate()
        );
    }
}
