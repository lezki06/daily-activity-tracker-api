package com.lezki.activity_tracker.dto.response;

import com.lezki.activity_tracker.entity.ActivityType;

import java.time.LocalDate;

public record WorkoutLogResponse(
        Long id,
        Long userId,
        ActivityType activityType,
        Integer durationMinutes,
        Integer stepsCount,
        Integer caloriesBurned,
        LocalDate logDate
) {
}
