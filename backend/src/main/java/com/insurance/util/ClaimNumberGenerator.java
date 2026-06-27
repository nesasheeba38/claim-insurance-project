package com.insurance.util;

import com.insurance.repository.ClaimRepository;
import com.insurance.repository.PolicyRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class ClaimNumberGenerator {

    private final AtomicLong counter = new AtomicLong(1);
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyyMMdd");

    @Autowired
    @Lazy
    private ClaimRepository claimRepository;

    @Autowired
    @Lazy
    private PolicyRepository policyRepository;

    public String generate() {
        String date = LocalDateTime.now().format(FORMATTER);
        while (true) {
            long seq = counter.getAndIncrement() % 10000;
            String candidate = String.format("CLM-%s-%04d", date, seq);
            if (claimRepository == null || !claimRepository.existsByClaimNumber(candidate)) {
                return candidate;
            }
        }
    }

    public String generatePolicyNumber(String policyType) {
        String date = LocalDateTime.now().format(FORMATTER);
        String prefix = policyType.substring(0, Math.min(3, policyType.length())).toUpperCase();
        while (true) {
            long seq = counter.getAndIncrement() % 100000;
            String candidate = String.format("POL-%s-%s-%05d", prefix, date, seq);
            if (policyRepository == null || !policyRepository.existsByPolicyNumber(candidate)) {
                return candidate;
            }
        }
    }
}

