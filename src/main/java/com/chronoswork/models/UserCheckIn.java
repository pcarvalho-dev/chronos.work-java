package com.chronoswork.models;

import com.chronoswork.enums.TimeLogStatus;
import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "user_check_in")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class UserCheckIn {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "user_id", nullable = false, insertable = false, updatable = false)
    private Long userId;

    @Column(name = "check_in", nullable = false)
    private LocalDateTime checkIn;

    @Column(name = "check_out")
    private LocalDateTime checkOut;

    @Column(name = "check_in_photo")
    private String checkInPhoto;

    @Column(name = "check_out_photo")
    private String checkOutPhoto;

    @Column(precision = 10, scale = 7)
    private BigDecimal latitude;

    @Column(precision = 10, scale = 7)
    private BigDecimal longitude;

    @Column(name = "check_in_location", columnDefinition = "TEXT")
    private String checkInLocation;

    @Column(name = "out_latitude", precision = 10, scale = 7)
    private BigDecimal outLatitude;

    @Column(name = "out_longitude", precision = 10, scale = 7)
    private BigDecimal outLongitude;

    @Column(name = "check_out_location", columnDefinition = "TEXT")
    private String checkOutLocation;

    // Campos para lançamento manual
    @Column(name = "is_manual", nullable = false)
    private Boolean isManual = false;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TimeLogStatus status = TimeLogStatus.APPROVED;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by")
    private User approver;

    @Column(name = "approved_by", insertable = false, updatable = false)
    private Long approverId;

    @Column(name = "approval_date")
    private LocalDateTime approvalDate;

    @Column(name = "rejection_reason", columnDefinition = "TEXT")
    private String rejectionReason;
}
