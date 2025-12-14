package com.chronoswork.repositories;

import com.chronoswork.models.UserMovementHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UserMovementHistoryRepository extends JpaRepository<UserMovementHistory, Long> {
    List<UserMovementHistory> findByUserIdOrderByCreatedAtDesc(Long userId);
    
    List<UserMovementHistory> findByCompanyIdOrderByCreatedAtDesc(Long companyId);
    
    @Query("SELECT h FROM UserMovementHistory h WHERE h.companyId = :companyId " +
           "AND (:userId IS NULL OR h.userId = :userId) " +
           "AND (:fieldName IS NULL OR h.fieldName = :fieldName) " +
           "AND (:startDate IS NULL OR h.createdAt >= :startDate) " +
           "AND (:endDate IS NULL OR h.createdAt <= :endDate) " +
           "ORDER BY h.createdAt DESC")
    List<UserMovementHistory> findByFilters(
        @Param("companyId") Long companyId,
        @Param("userId") Long userId,
        @Param("fieldName") String fieldName,
        @Param("startDate") LocalDateTime startDate,
        @Param("endDate") LocalDateTime endDate
    );
}
