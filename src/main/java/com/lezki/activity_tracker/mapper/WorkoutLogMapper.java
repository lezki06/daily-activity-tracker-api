package com.lezki.activity_tracker.mapper;

import com.lezki.activity_tracker.dto.request.CreateWorkoutLogRequest;
import com.lezki.activity_tracker.dto.response.WorkoutLogResponse;
import com.lezki.activity_tracker.entity.User;
import com.lezki.activity_tracker.entity.WorkoutLog;
import org.springframework.stereotype.Component;

@Component
public class WorkoutLogMapper {

    public WorkoutLog toEntity(CreateWorkoutLogRequest request, User user) {
        return WorkoutLog.builder()
                .user(user)
                .activityType(request.activityType())
                .durationMinutes(request.durationMinutes())
                .stepsCount(request.stepsCount())
                .caloriesBurned(request.caloriesBurned())
                .logDate(request.logDate())
                .build();
    }

    public WorkoutLogResponse toResponse(WorkoutLog workoutLog) {
        return new WorkoutLogResponse(
                workoutLog.getId(),
                workoutLog.getUser().getId(),
                workoutLog.getActivityType(),
                workoutLog.getDurationMinutes(),
                workoutLog.getStepsCount(),
                workoutLog.getCaloriesBurned(),
                workoutLog.getLogDate()
        );
    }
}
