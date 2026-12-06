package com.lezki.activity_tracker.repository;

import com.lezki.activity_tracker.entity.MealLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface MealLogRepository extends JpaRepository<MealLog, Long> {

    Page<MealLog> findByUserId(Long userId, Pageable pageable);

    Page<MealLog> findByUserIdAndLogDate(Long userId, LocalDate logDate, Pageable pageable);

    @Query("SELECT COALESCE(SUM(m.calories), 0) FROM MealLog m " +
           "WHERE m.user.id = :userId AND m.logDate = :logDate")
    Integer sumCaloriesByUserIdAndDate(@Param("userId") Long userId,
                                       @Param("logDate") LocalDate logDate);

    @Query("SELECT m.logDate, COALESCE(SUM(m.calories), 0) FROM MealLog m " +
           "WHERE m.user.id = :userId AND m.logDate BETWEEN :startDate AND :endDate " +
           "GROUP BY m.logDate")
    List<Object[]> sumDailyCaloriesBetween(@Param("userId") Long userId,
                                           @Param("startDate") LocalDate startDate,
                                           @Param("endDate") LocalDate endDate);
}
