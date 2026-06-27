package com.insurance.entity;

import com.insurance.enums.FraudRiskLevel;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "fraud_detection_results")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FraudDetectionResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "claim_id", nullable = false)
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private Claim claim;

    @Column(nullable = false, precision = 5, scale = 4)
    private BigDecimal fraudScore;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FraudRiskLevel riskLevel;

    @Column(columnDefinition = "TEXT")
    private String detectedPatterns;

    @Column(columnDefinition = "TEXT")
    private String riskFactors;

    @Column(columnDefinition = "TEXT")
    private String mlModelOutput;

    private String modelVersion;

    private boolean manualReviewRequired;

    private boolean reviewed;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    private User reviewedBy;

    private String reviewNotes;

    private LocalDateTime reviewedAt;

    @CreationTimestamp
    private LocalDateTime analyzedAt;
}
