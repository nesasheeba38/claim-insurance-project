package com.insurance.entity;

import com.insurance.enums.ApprovalStatus;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "approval_workflows")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApprovalWorkflow {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Claim claim;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private ApprovalStatus status = ApprovalStatus.PENDING;

    @Column(nullable = false)
    @Builder.Default
    private int currentStep = 1;

    @Column(nullable = false)
    @Builder.Default
    private int totalSteps = 3;

    private String currentStepName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "current_approver_id")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User currentApprover;

    @Column(precision = 15, scale = 2)
    private BigDecimal recommendedAmount;

    private String comments;

    private LocalDateTime dueDate;

    private LocalDateTime completedAt;

    @OneToMany(mappedBy = "workflow", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private List<ApprovalStep> steps;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
