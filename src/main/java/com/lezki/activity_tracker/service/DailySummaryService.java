package com.lezki.activity_tracker.service;

import com.lezki.activity_tracker.dto.response.DailySummaryResponse;
import com.lezki.activity_tracker.dto.response.WeeklyReportResponse;
import com.lezki.activity_tracker.entity.User;
import com.lezki.activity_tracker.repository.MealLogRepository;
import com.lezki.activity_tracker.repository.WorkoutLogRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class DailySummaryService {

    private static final int WEEKLY_DAYS = 7;

    private final UserService userService;
    private final MealLogRepository mealLogRepository;
    private final WorkoutLogRepository workoutLogRepository;

    @Transactional(readOnly = true)
    public DailySummaryResponse getDailySummary(Long userId, LocalDate date) {
        User user = userService.findUserEntityOrThrow(userId);

        int totalIntake = safeInt(mealLogRepository.sumCaloriesByUserIdAndDate(userId, date));
        int totalBurned = safeInt(workoutLogRepository.sumCaloriesBurnedByUserIdAndDate(userId, date));
        int totalSteps = safeInt(workoutLogRepository.sumStepsByUserIdAndDate(userId, date));

        int netCalories = totalIntake - totalBurned;
        int remainingCalorieGoal = user.getDailyCalorieGoal() - netCalories;
        boolean stepGoalCompleted = totalSteps >= user.getDailyStepGoal();
        String statusMessage = buildStatusMessage(remainingCalorieGoal);

        return new DailySummaryResponse(
                user.getId(),
                date,
                user.getDailyCalorieGoal(),
                user.getDailyStepGoal(),
                totalIntake,
                totalBurned,
                netCalories,
                remainingCalorieGoal,
                totalSteps,
                stepGoalCompleted,
                statusMessage
        );
    }

    @Transactional(readOnly = true)
    public WeeklyReportResponse getWeeklyReport(Long userId, LocalDate startDate) {
        User user = userService.findUserEntityOrThrow(userId);
        LocalDate endDate = startDate.plusDays(WEEKLY_DAYS - 1L);

        Map<LocalDate, Integer> dailyIntakeMap = new HashMap<>();
        List<Object[]> mealRows = mealLogRepository.sumDailyCaloriesBetween(userId, startDate, endDate);
        for (Object[] row : mealRows) {
            LocalDate day = (LocalDate) row[0];
            int intake = ((Number) row[1]).intValue();
            dailyIntakeMap.put(day, intake);
        }

        Map<LocalDate, Integer> dailyBurnedMap = new HashMap<>();
        Map<LocalDate, Integer> dailyStepsMap = new HashMap<>();
        List<Object[]> workoutRows = workoutLogRepository.sumDailyWorkoutsBetween(userId, startDate, endDate);
        for (Object[] row : workoutRows) {
            LocalDate day = (LocalDate) row[0];
            int burned = ((Number) row[1]).intValue();
            int steps = ((Number) row[2]).intValue();
            dailyBurnedMap.put(day, burned);
            dailyStepsMap.put(day, steps);
        }

        int totalIntake = 0;
        int totalBurned = 0;
        int totalSteps = 0;
        int calorieGoalMetDays = 0;
        int stepGoalMetDays = 0;

        for (int i = 0; i < WEEKLY_DAYS; i++) {
            LocalDate currentDay = startDate.plusDays(i);
            int intake = dailyIntakeMap.getOrDefault(currentDay, 0);
            int burned = dailyBurnedMap.getOrDefault(currentDay, 0);
            int steps = dailyStepsMap.getOrDefault(currentDay, 0);

            totalIntake += intake;
            totalBurned += burned;
            totalSteps += steps;

            int netCalories = intake - burned;
            if (intake > 0 && netCalories <= user.getDailyCalorieGoal()) {
                calorieGoalMetDays++;
            }
            if (steps >= user.getDailyStepGoal()) {
                stepGoalMetDays++;
            }
        }

        double averageDailyCalorieIntake = roundTwoDecimals((double) totalIntake / WEEKLY_DAYS);
        double calorieGoalAchievementRate = roundTwoDecimals(((double) calorieGoalMetDays / WEEKLY_DAYS) * 100.0);
        double stepGoalAchievementRate = roundTwoDecimals(((double) stepGoalMetDays / WEEKLY_DAYS) * 100.0);

        return new WeeklyReportResponse(
                user.getId(),
                startDate,
                endDate,
                averageDailyCalorieIntake,
                totalIntake,
                totalBurned,
                totalSteps,
                calorieGoalMetDays,
                stepGoalMetDays,
                calorieGoalAchievementRate,
                stepGoalAchievementRate
        );
    }

    private String buildStatusMessage(int remainingCalorieGoal) {
        if (remainingCalorieGoal > 0) {
            return "Hedefin " + remainingCalorieGoal + " kcal altındasın";
        }
        if (remainingCalorieGoal == 0) {
            return "Günlük kalori hedefine tam ulaştın";
        }
        return "Hedefini " + Math.abs(remainingCalorieGoal) + " kcal aştın";
    }

    private int safeInt(Integer value) {
        return value != null ? value : 0;
    }

    private double roundTwoDecimals(double value) {
        return BigDecimal.valueOf(value)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();
    }
}
