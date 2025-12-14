package com.chronoswork.repositories;

import com.chronoswork.enums.TimeLogStatus;
import com.chronoswork.models.UserCheckIn;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserCheckInRepository extends JpaRepository<UserCheckIn, Long> {
    Optional<UserCheckIn> findByUserIdAndCheckOutIsNull(Long userId);
    
    List<UserCheckIn> findByUserIdOrderByCheckInDesc(Long userId);
    
    @Query("SELECT u FROM UserCheckIn u WHERE u.userId = :userId " +
           "AND (:startDate IS NULL OR u.checkIn >= :startDate) " +
           "AND (:endDate IS NULL OR u.checkIn <= :endDate) " +
           "ORDER BY u.checkIn DESC")
    List<UserCheckIn> findByUserIdAndDateRange(
        @Param("userId") Long userId,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
    
    List<UserCheckIn> findByStatusAndIsManual(TimeLogStatus status, Boolean isManual);
    
    List<UserCheckIn> findByStatusOrderByCheckInDesc(TimeLogStatus status);
}
