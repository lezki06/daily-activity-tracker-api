package com.lezki.activity_tracker.service;

import com.lezki.activity_tracker.dto.request.CreateMealLogRequest;
import com.lezki.activity_tracker.entity.MealType;
import com.lezki.activity_tracker.exception.InvalidLogDateException;
import com.lezki.activity_tracker.mapper.MealLogMapper;
import com.lezki.activity_tracker.repository.MealLogRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class MealLogServiceTest {

    @Mock
    private MealLogRepository mealLogRepository;

    @Mock
    private UserService userService;

    @Mock
    private MealLogMapper mealLogMapper;

    @InjectMocks
    private MealLogService mealLogService;

    @Test
    void addMealLog_whenLogDateIsInFuture_throwsInvalidLogDateException() {
        CreateMealLogRequest futureRequest = new CreateMealLogRequest(
                MealType.LUNCH,
                "Grilled Chicken",
                650,
                45.0,
                LocalDate.now().plusDays(1)
        );

        assertThatThrownBy(() -> mealLogService.addMealLog(1L, futureRequest))
                .isInstanceOf(InvalidLogDateException.class)
                .hasMessageContaining("future");

        verifyNoInteractions(userService, mealLogRepository);
    }
}
