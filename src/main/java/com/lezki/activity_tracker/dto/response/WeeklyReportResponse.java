package com.lezki.activity_tracker.dto.response;

import java.time.LocalDate;

public record WeeklyReportResponse(
        Long userId,
        LocalDate startDate,
        LocalDate endDate,
        Double averageDailyCalorieIntake,
        Integer totalCaloriesIntake,
        Integer totalCaloriesBurned,
        Integer totalSteps,
        Integer calorieGoalMetDays,
        Integer stepGoalMetDays,
        Double calorieGoalAchievementRate,
        Double stepGoalAchievementRate
) {
}
