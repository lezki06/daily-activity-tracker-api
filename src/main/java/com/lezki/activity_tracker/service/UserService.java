package com.lezki.activity_tracker.service;

import com.lezki.activity_tracker.dto.request.CreateUserRequest;
import com.lezki.activity_tracker.dto.request.UpdateUserGoalsRequest;
import com.lezki.activity_tracker.dto.response.UserResponse;
import com.lezki.activity_tracker.entity.User;
import com.lezki.activity_tracker.exception.DuplicateEmailException;
import com.lezki.activity_tracker.exception.ResourceNotFoundException;
import com.lezki.activity_tracker.mapper.UserMapper;
import com.lezki.activity_tracker.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Transactional
    public UserResponse createUser(CreateUserRequest request) {
        String normalizedEmail = request.email().trim().toLowerCase();
        if (userRepository.existsByEmailIgnoreCase(normalizedEmail)) {
            throw new DuplicateEmailException("Email is already registered: " + normalizedEmail);
        }

        User user = userMapper.toEntity(request);
        User savedUser = userRepository.save(user);
        return userMapper.toResponse(savedUser);
    }

    @Transactional(readOnly = true)
    public UserResponse getUserById(Long id) {
        User user = findUserEntityOrThrow(id);
        return userMapper.toResponse(user);
    }

    @Transactional
    public UserResponse updateUserGoals(Long id, UpdateUserGoalsRequest request) {
        User user = findUserEntityOrThrow(id);
        user.setDailyCalorieGoal(request.dailyCalorieGoal());
        user.setDailyStepGoal(request.dailyStepGoal());
        User updatedUser = userRepository.save(user);
        return userMapper.toResponse(updatedUser);
    }

    @Transactional(readOnly = true)
    public User findUserEntityOrThrow(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("User not found with id: " + id));
    }
}
