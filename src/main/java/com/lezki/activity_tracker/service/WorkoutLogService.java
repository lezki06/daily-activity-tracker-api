package com.lezki.activity_tracker.service;

import com.lezki.activity_tracker.dto.request.CreateWorkoutLogRequest;
import com.lezki.activity_tracker.dto.response.WorkoutLogResponse;
import com.lezki.activity_tracker.entity.User;
import com.lezki.activity_tracker.entity.WorkoutLog;
import com.lezki.activity_tracker.exception.InvalidLogDateException;
import com.lezki.activity_tracker.exception.ResourceNotFoundException;
import com.lezki.activity_tracker.mapper.WorkoutLogMapper;
import com.lezki.activity_tracker.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class WorkoutLogService {

    private final WorkoutLogRepository workoutLogRepository;
    private final UserService userService;
    private final WorkoutLogMapper workoutLogMapper;

    @Transactional
    public WorkoutLogResponse addWorkoutLog(Long userId, CreateWorkoutLogRequest request) {
        validateLogDateNotInFuture(request.logDate());
        User user = userService.findUserEntityOrThrow(userId);

        WorkoutLog workoutLog = workoutLogMapper.toEntity(request, user);
        WorkoutLog savedWorkout = workoutLogRepository.save(workoutLog);
        return workoutLogMapper.toResponse(savedWorkout);
    }

    @Transactional(readOnly = true)
    public Page<WorkoutLogResponse> getWorkoutsByUser(Long userId, LocalDate date, Pageable pageable) {
        userService.findUserEntityOrThrow(userId);

        Page<WorkoutLog> page = (date != null)
                ? workoutLogRepository.findByUserIdAndLogDate(userId, date, pageable)
                : workoutLogRepository.findByUserId(userId, pageable);

        return page.map(workoutLogMapper::toResponse);
    }

    @Transactional
    public void deleteWorkoutLog(Long workoutId) {
        if (!workoutLogRepository.existsById(workoutId)) {
            throw new ResourceNotFoundException("Workout log not found with id: " + workoutId);
        }
        workoutLogRepository.deleteById(workoutId);
    }

    private void validateLogDateNotInFuture(LocalDate logDate) {
        if (logDate.isAfter(LocalDate.now())) {
            throw new InvalidLogDateException("Log date cannot be in the future: " + logDate);
        }
    }
}
