package com.insurance.dto.response;

import com.insurance.enums.DocumentType;
import lombok.*;

import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class DocumentResponse {
    private Long id;
    private String fileName;
    private String originalFileName;
    private String contentType;
    private Long fileSize;
    private DocumentType documentType;
    private String description;
    private boolean verified;
    private String verificationNotes;
    private LocalDateTime verifiedAt;
    private Long claimId;
    private Long policyId;
    private UserResponse uploadedBy;
    private String downloadUrl;
    private LocalDateTime createdAt;
}
