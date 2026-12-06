package com.lezki.activity_tracker.repository;

import com.lezki.activity_tracker.entity.WorkoutLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface WorkoutLogRepository extends JpaRepository<WorkoutLog, Long> {

    Page<WorkoutLog> findByUserId(Long userId, Pageable pageable);

    Page<WorkoutLog> findByUserIdAndLogDate(Long userId, LocalDate logDate, Pageable pageable);

    @Query("SELECT COALESCE(SUM(w.caloriesBurned), 0) FROM WorkoutLog w " +
           "WHERE w.user.id = :userId AND w.logDate = :logDate")
    Integer sumCaloriesBurnedByUserIdAndDate(@Param("userId") Long userId,
                                             @Param("logDate") LocalDate logDate);

    @Query("SELECT COALESCE(SUM(w.stepsCount), 0) FROM WorkoutLog w " +
           "WHERE w.user.id = :userId AND w.logDate = :logDate")
    Integer sumStepsByUserIdAndDate(@Param("userId") Long userId,
                                    @Param("logDate") LocalDate logDate);

    @Query("SELECT w.logDate, COALESCE(SUM(w.caloriesBurned), 0), COALESCE(SUM(w.stepsCount), 0) " +
           "FROM WorkoutLog w " +
           "WHERE w.user.id = :userId AND w.logDate BETWEEN :startDate AND :endDate " +
           "GROUP BY w.logDate")
    List<Object[]> sumDailyWorkoutsBetween(@Param("userId") Long userId,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
}
