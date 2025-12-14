package com.chronoswork.repositories;

import com.chronoswork.models.AuditConfiguration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface AuditConfigurationRepository extends JpaRepository<AuditConfiguration, Long> {
    Optional<AuditConfiguration> findByCompanyId(Long companyId);
}
