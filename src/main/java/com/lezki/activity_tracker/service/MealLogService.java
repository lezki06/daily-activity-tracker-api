package com.lezki.activity_tracker.service;

import com.lezki.activity_tracker.dto.request.CreateMealLogRequest;
import com.lezki.activity_tracker.dto.response.MealLogResponse;
import com.lezki.activity_tracker.entity.MealLog;
import com.lezki.activity_tracker.entity.User;
import com.lezki.activity_tracker.exception.InvalidLogDateException;
import com.lezki.activity_tracker.mapper.MealLogMapper;
import com.lezki.activity_tracker.repository.MealLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class MealLogService {

    private final MealLogRepository mealLogRepository;
    private final UserService userService;
    private final MealLogMapper mealLogMapper;

    @Transactional
    public MealLogResponse addMealLog(Long userId, CreateMealLogRequest request) {
        validateLogDateNotInFuture(request.logDate());
        User user = userService.findUserEntityOrThrow(userId);

        MealLog mealLog = mealLogMapper.toEntity(request, user);
        MealLog savedMeal = mealLogRepository.save(mealLog);
        return mealLogMapper.toResponse(savedMeal);
    }

    @Transactional(readOnly = true)
    public Page<MealLogResponse> getMealsByUser(Long userId, LocalDate date, Pageable pageable) {
        userService.findUserEntityOrThrow(userId);

        Page<MealLog> page = (date != null)
                ? mealLogRepository.findByUserIdAndLogDate(userId, date, pageable)
                : mealLogRepository.findByUserId(userId, pageable);

        return page.map(mealLogMapper::toResponse);
    }

    private void validateLogDateNotInFuture(LocalDate logDate) {
        if (logDate.isAfter(LocalDate.now())) {
            throw new InvalidLogDateException("Log date cannot be in the future: " + logDate);
        }
    }
}
