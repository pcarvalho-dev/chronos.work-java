package com.chronoswork.repositories;

import com.chronoswork.models.Invitation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface InvitationRepository extends JpaRepository<Invitation, Long> {
    Optional<Invitation> findByCode(String code);
    
    List<Invitation> findByCompanyId(Long companyId);
    
    List<Invitation> findByCompanyIdAndIsActiveAndIsUsed(Long companyId, Boolean isActive, Boolean isUsed);
    
    Optional<Invitation> findByEmailAndIsActiveAndIsUsed(String email, Boolean isActive, Boolean isUsed);
}
