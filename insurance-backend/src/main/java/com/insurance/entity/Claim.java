package com.insurance.entity;

import com.insurance.enums.ClaimStatus;
import com.insurance.enums.FraudRiskLevel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "claims")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Claim {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String claimNumber;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false)
    private LocalDate incidentDate;

    private String incidentLocation;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ClaimStatus status = ClaimStatus.SUBMITTED;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal claimedAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal approvedAmount;

    @Column(precision = 15, scale = 2)
    private BigDecimal settledAmount;

    // Fraud Detection Fields
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private FraudRiskLevel fraudRiskLevel = FraudRiskLevel.LOW;

    @Column(precision = 5, scale = 4)
    private BigDecimal fraudScore;

    @Column(columnDefinition = "TEXT")
    private String fraudReasons;

    private boolean fraudFlagged;

    // Verification
    private boolean documentsVerified;
    private boolean policyValid;

    private String rejectionReason;

    private LocalDateTime submittedAt;
    private LocalDateTime verifiedAt;
    private LocalDateTime approvedAt;
    private LocalDateTime settledAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User customer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "policy_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Policy policy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assigned_adjuster_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User assignedAdjuster;

    @OneToMany(mappedBy = "claim", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<Document> documents;

    @OneToMany(mappedBy = "claim", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ClaimNote> notes;

    @OneToOne(mappedBy = "claim", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private ApprovalWorkflow approvalWorkflow;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
