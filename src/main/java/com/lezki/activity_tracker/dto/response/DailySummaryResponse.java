package com.lezki.activity_tracker.dto.response;

import java.time.LocalDate;

public record DailySummaryResponse(
        Long userId,
        LocalDate date,
        Integer dailyCalorieGoal,
        Integer dailyStepGoal,
        Integer totalIntake,
        Integer totalBurned,
        Integer netCalories,
        Integer remainingCalorieGoal,
        Integer totalSteps,
        Boolean stepGoalCompleted,
        String statusMessage
) {
}
