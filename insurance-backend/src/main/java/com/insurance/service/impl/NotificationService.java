package com.insurance.service.impl;

import com.insurance.entity.*;
import com.insurance.repository.NotificationRepository;
import com.insurance.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final SecurityUtils securityUtils;

    public void sendClaimSubmittedNotification(Claim claim) {
        createNotification(
                claim.getCustomer(),
                "Claim Submitted Successfully",
                "Your claim " + claim.getClaimNumber() + " has been submitted and is under review.",
                "CLAIM_UPDATE",
                claim.getId().toString(),
                "CLAIM"
        );
    }

    public void sendClaimStatusUpdateNotification(Claim claim) {
        createNotification(
                claim.getCustomer(),
                "Claim Status Updated",
                "Your claim " + claim.getClaimNumber() + " status has been updated to: " + claim.getStatus(),
                "CLAIM_UPDATE",
                claim.getId().toString(),
                "CLAIM"
        );
    }

    public void sendFraudAlertNotification(User admin, Claim claim) {
        createNotification(
                admin,
                "Fraud Alert",
                "Claim " + claim.getClaimNumber() + " has been flagged for potential fraud. Risk Level: "
                        + claim.getFraudRiskLevel(),
                "FRAUD_ALERT",
                claim.getId().toString(),
                "CLAIM"
        );
    }

    public void sendPolicyExpiryNotification(User customer, Policy policy) {
        createNotification(
                customer,
                "Policy Expiring Soon",
                "Your policy " + policy.getPolicyNumber() + " is expiring on " + policy.getEndDate(),
                "POLICY_EXPIRY",
                policy.getId().toString(),
                "POLICY"
        );
    }

    private void createNotification(User user, String title, String message,
                                    String type, String refId, String refType) {
        Notification notification = Notification.builder()
                .user(user)
                .title(title)
                .message(message)
                .type(type)
                .referenceId(refId)
                .referenceType(refType)
                .read(false)
                .build();
        notificationRepository.save(notification);
    }

    public Page<Map<String, Object>> getMyNotifications(int page, int size) {
        Long userId = securityUtils.getCurrentUserId();
        Pageable pageable = PageRequest.of(page, size);
        return notificationRepository.findByUserIdOrderByCreatedAtDesc(userId, pageable)
                .map(this::toMap);
    }

    public long getUnreadCount() {
        return notificationRepository.countByUserIdAndReadFalse(securityUtils.getCurrentUserId());
    }

    @Transactional
    public void markAsRead(Long notificationId) {
        notificationRepository.findById(notificationId).ifPresent(n -> {
            n.setRead(true);
            n.setReadAt(LocalDateTime.now());
            notificationRepository.save(n);
        });
    }

    @Transactional
    public int markAllAsRead() {
        return notificationRepository.markAllAsRead(securityUtils.getCurrentUserId());
    }

    private Map<String, Object> toMap(Notification n) {
        return Map.of(
                "id", n.getId(),
                "title", n.getTitle(),
                "message", n.getMessage(),
                "type", n.getType(),
                "read", n.isRead(),
                "referenceId", n.getReferenceId() != null ? n.getReferenceId() : "",
                "referenceType", n.getReferenceType() != null ? n.getReferenceType() : "",
                "createdAt", n.getCreatedAt().toString()
        );
    }
}
