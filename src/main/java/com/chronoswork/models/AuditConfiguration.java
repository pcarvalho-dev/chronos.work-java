package com.chronoswork.models;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "audit_configuration")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class AuditConfiguration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "company_id", nullable = false, unique = true)
    private Long companyId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", insertable = false, updatable = false)
    private Company company;

    @ElementCollection
    @CollectionTable(name = "audit_configuration_tracked_fields", joinColumns = @JoinColumn(name = "audit_configuration_id"))
    @Column(name = "field_name")
    private List<String> trackedFields = new ArrayList<>();

    @Column(name = "require_justification", nullable = false)
    private Boolean requireJustification = false;

    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled = true;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
