package com.lezki.activity_tracker.service;

import com.lezki.activity_tracker.dto.response.DailySummaryResponse;
import com.lezki.activity_tracker.dto.response.WeeklyReportResponse;
import com.lezki.activity_tracker.entity.User;
import com.lezki.activity_tracker.repository.MealLogRepository;
import com.lezki.activity_tracker.repository.WorkoutLogRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DailySummaryServiceTest {

    @Mock
    private UserService userService;

    @Mock
    private MealLogRepository mealLogRepository;

    @Mock
    private WorkoutLogRepository workoutLogRepository;

    @InjectMocks
    private DailySummaryService dailySummaryService;

    private User sampleUser;

    @BeforeEach
    void setUp() {
        sampleUser = User.builder()
                .id(1L)
                .fullName("Ahmet Yilmaz")
                .email("ahmet@example.com")
                .dailyCalorieGoal(2200)
                .dailyStepGoal(10000)
                .build();
    }

    @Test
    void getDailySummary_whenUnderCalorieGoalAndStepGoalCompleted_returnsExpectedMetrics() {
        LocalDate targetDate = LocalDate.of(2026, 12, 6);

        when(userService.findUserEntityOrThrow(1L)).thenReturn(sampleUser);
        when(mealLogRepository.sumCaloriesByUserIdAndDate(1L, targetDate)).thenReturn(2450);
        when(workoutLogRepository.sumCaloriesBurnedByUserIdAndDate(1L, targetDate)).thenReturn(400);
        when(workoutLogRepository.sumStepsByUserIdAndDate(1L, targetDate)).thenReturn(11200);

        DailySummaryResponse summary = dailySummaryService.getDailySummary(1L, targetDate);

        assertThat(summary.userId()).isEqualTo(1L);
        assertThat(summary.totalIntake()).isEqualTo(2450);
        assertThat(summary.totalBurned()).isEqualTo(400);
        assertThat(summary.netCalories()).isEqualTo(2050);
        assertThat(summary.remainingCalorieGoal()).isEqualTo(150);
        assertThat(summary.totalSteps()).isEqualTo(11200);
        assertThat(summary.stepGoalCompleted()).isTrue();
        assertThat(summary.statusMessage()).isEqualTo("Hedefin 150 kcal altındasın");
    }

    @Test
    void getDailySummary_whenCalorieGoalExceededAndStepsBelowGoal_returnsExceededStatus() {
        LocalDate targetDate = LocalDate.of(2026, 12, 6);

        when(userService.findUserEntityOrThrow(1L)).thenReturn(sampleUser);
        when(mealLogRepository.sumCaloriesByUserIdAndDate(1L, targetDate)).thenReturn(2800);
        when(workoutLogRepository.sumCaloriesBurnedByUserIdAndDate(1L, targetDate)).thenReturn(300);
        when(workoutLogRepository.sumStepsByUserIdAndDate(1L, targetDate)).thenReturn(4500);

        DailySummaryResponse summary = dailySummaryService.getDailySummary(1L, targetDate);

        assertThat(summary.netCalories()).isEqualTo(2500);
        assertThat(summary.remainingCalorieGoal()).isEqualTo(-300);
        assertThat(summary.stepGoalCompleted()).isFalse();
        assertThat(summary.statusMessage()).isEqualTo("Hedefini 300 kcal aştın");
    }

    @Test
    void getWeeklyReport_calculatesTotalsAveragesAndGoalAchievementRates() {
        LocalDate startDate = LocalDate.of(2026, 11, 30);
        LocalDate endDate = startDate.plusDays(6);

        when(userService.findUserEntityOrThrow(1L)).thenReturn(sampleUser);
        when(mealLogRepository.sumDailyCaloriesBetween(1L, startDate, endDate)).thenReturn(List.of(
                new Object[]{LocalDate.of(2026, 11, 30), 2100L},
                new Object[]{LocalDate.of(2026, 12, 1), 2800L}
        ));
        when(workoutLogRepository.sumDailyWorkoutsBetween(1L, startDate, endDate)).thenReturn(List.of(
                new Object[]{LocalDate.of(2026, 11, 30), 300L, 12000L},
                new Object[]{LocalDate.of(2026, 12, 1), 200L, 6000L}
        ));

        WeeklyReportResponse report = dailySummaryService.getWeeklyReport(1L, startDate);

        assertThat(report.startDate()).isEqualTo(startDate);
        assertThat(report.endDate()).isEqualTo(endDate);
        assertThat(report.totalCaloriesIntake()).isEqualTo(4900);
        assertThat(report.totalCaloriesBurned()).isEqualTo(500);
        assertThat(report.totalSteps()).isEqualTo(18000);
        assertThat(report.averageDailyCalorieIntake()).isEqualTo(700.0);
        assertThat(report.calorieGoalMetDays()).isEqualTo(1);
        assertThat(report.stepGoalMetDays()).isEqualTo(1);
        assertThat(report.calorieGoalAchievementRate()).isEqualTo(14.29);
        assertThat(report.stepGoalAchievementRate()).isEqualTo(14.29);
    }
}
