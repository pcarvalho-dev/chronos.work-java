package com.chronoswork.repositories;

import com.chronoswork.enums.UserRole;
import com.chronoswork.models.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByEmail(String email);
    
    List<User> findByCompanyId(Long companyId);
    
    List<User> findByCompanyIdAndRole(Long companyId, UserRole role);
    
    List<User> findByCompanyIdAndRoleAndIsApproved(Long companyId, UserRole role, Boolean isApproved);
    
    Optional<User> findByResetPasswordToken(String token);
    
    boolean existsByEmail(String email);
}
