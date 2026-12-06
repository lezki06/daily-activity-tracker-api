package com.lezki.activity_tracker.mapper;

import com.lezki.activity_tracker.dto.request.CreateUserRequest;
import com.lezki.activity_tracker.dto.response.UserResponse;
import com.lezki.activity_tracker.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    public User toEntity(CreateUserRequest request) {
        return User.builder()
                .fullName(request.fullName().trim())
                .email(request.email().trim().toLowerCase())
                .dailyCalorieGoal(request.dailyCalorieGoal())
                .dailyStepGoal(request.dailyStepGoal())
                .build();
    }

    public UserResponse toResponse(User user) {
        return new UserResponse(
                user.getId(),
                user.getFullName(),
                user.getEmail(),
                user.getDailyCalorieGoal(),
                user.getDailyStepGoal(),
                user.getCreatedAt()
        );
    }
}
