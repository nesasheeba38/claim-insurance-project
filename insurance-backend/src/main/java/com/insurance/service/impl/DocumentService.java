package com.insurance.service.impl;

import com.insurance.dto.response.DocumentResponse;
import com.insurance.entity.*;
import com.insurance.enums.DocumentType;
import com.insurance.exception.BusinessException;
import com.insurance.exception.ResourceNotFoundException;
import com.insurance.repository.*;
import com.insurance.util.SecurityUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final ClaimRepository claimRepository;
    private final PolicyRepository policyRepository;
    private final SecurityUtils securityUtils;

    @Value("${app.upload.dir}")
    private String uploadDir;

    @Transactional
    public DocumentResponse uploadClaimDocument(Long claimId, MultipartFile file,
                                                DocumentType documentType, String description) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", claimId));

        User currentUser = securityUtils.getCurrentUser();
        if (!securityUtils.isAdmin() && !securityUtils.isAdjuster()) {
            if (!claim.getCustomer().getId().equals(currentUser.getId())) {
                throw new BusinessException("Access denied to this claim");
            }
        }

        String savedFileName = saveFile(file, "claims/" + claimId);

        Document document = Document.builder()
                .fileName(savedFileName)
                .originalFileName(file.getOriginalFilename())
                .filePath("claims/" + claimId + "/" + savedFileName)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .documentType(documentType)
                .description(description)
                .claim(claim)
                .uploadedBy(currentUser)
                .verified(false)
                .build();

        documentRepository.save(document);
        log.info("Document uploaded for claim {}: {}", claimId, savedFileName);
        return mapToResponse(document);
    }

    @Transactional
    public DocumentResponse uploadPolicyDocument(Long policyId, MultipartFile file,
                                                 DocumentType documentType, String description) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", policyId));

        User currentUser = securityUtils.getCurrentUser();
        if (!securityUtils.isAdmin() && !securityUtils.isAdjuster()) {
            if (!policy.getCustomer().getId().equals(currentUser.getId())) {
                if (policy.getAgent() == null || !policy.getAgent().getId().equals(currentUser.getId())) {
                    throw new BusinessException("Access denied to this policy");
                }
            }
        }

        String savedFileName = saveFile(file, "policies/" + policyId);

        Document document = Document.builder()
                .fileName(savedFileName)
                .originalFileName(file.getOriginalFilename())
                .filePath("policies/" + policyId + "/" + savedFileName)
                .contentType(file.getContentType())
                .fileSize(file.getSize())
                .documentType(documentType)
                .description(description)
                .policy(policy)
                .uploadedBy(currentUser)
                .verified(false)
                .build();

        documentRepository.save(document);
        return mapToResponse(document);
    }

    public List<DocumentResponse> getClaimDocuments(Long claimId) {
        Claim claim = claimRepository.findById(claimId)
                .orElseThrow(() -> new ResourceNotFoundException("Claim", claimId));
        if (!securityUtils.isAdmin() && !securityUtils.isAdjuster()) {
            if (!claim.getCustomer().getId().equals(securityUtils.getCurrentUserId())) {
                throw new BusinessException("Access denied to this claim");
            }
        }
        return documentRepository.findByClaimId(claimId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<DocumentResponse> getPolicyDocuments(Long policyId) {
        Policy policy = policyRepository.findById(policyId)
                .orElseThrow(() -> new ResourceNotFoundException("Policy", policyId));
        if (!securityUtils.isAdmin() && !securityUtils.isAdjuster()) {
            Long currentUserId = securityUtils.getCurrentUserId();
            if (!policy.getCustomer().getId().equals(currentUserId)) {
                if (policy.getAgent() == null || !policy.getAgent().getId().equals(currentUserId)) {
                    throw new BusinessException("Access denied to this policy");
                }
            }
        }
        return documentRepository.findByPolicyId(policyId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public Resource downloadDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));
        checkDocumentAccess(document);
        try {
            Path filePath = Paths.get(uploadDir).resolve(document.getFilePath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            if (!resource.exists()) {
                throw new ResourceNotFoundException("File not found on disk: " + document.getOriginalFileName());
            }
            return resource;
        } catch (MalformedURLException e) {
            throw new BusinessException("Could not read file: " + e.getMessage());
        }
    }

    @Transactional
    public DocumentResponse verifyDocument(Long documentId, boolean verified, String notes) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));
        document.setVerified(verified);
        document.setVerificationNotes(notes);
        document.setVerifiedAt(java.time.LocalDateTime.now());
        documentRepository.save(document);
        return mapToResponse(document);
    }

    @Transactional
    public void deleteDocument(Long documentId) {
        Document document = documentRepository.findById(documentId)
                .orElseThrow(() -> new ResourceNotFoundException("Document", documentId));
        try {
            Path filePath = Paths.get(uploadDir).resolve(document.getFilePath()).normalize();
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            log.warn("Could not delete file from disk: {}", e.getMessage());
        }
        documentRepository.delete(document);
    }

    private void checkDocumentAccess(Document doc) {
        if (securityUtils.isAdmin() || securityUtils.isAdjuster()) {
            return;
        }
        Long currentUserId = securityUtils.getCurrentUserId();
        if (doc.getClaim() != null) {
            if (!doc.getClaim().getCustomer().getId().equals(currentUserId)) {
                throw new BusinessException("Access denied to this document");
            }
        } else if (doc.getPolicy() != null) {
            Policy policy = doc.getPolicy();
            if (!policy.getCustomer().getId().equals(currentUserId)) {
                if (policy.getAgent() == null || !policy.getAgent().getId().equals(currentUserId)) {
                    throw new BusinessException("Access denied to this document");
                }
            }
        }
    }

    private String saveFile(MultipartFile file, String subDir) {
        if (file.isEmpty()) throw new BusinessException("Cannot upload empty file");

        String originalFilename = file.getOriginalFilename();
        String extension = originalFilename != null && originalFilename.contains(".")
                ? originalFilename.substring(originalFilename.lastIndexOf("."))
                : "";
        String savedFileName = UUID.randomUUID() + extension;

        try {
            Path targetDir = Paths.get(uploadDir, subDir).toAbsolutePath().normalize();
            Files.createDirectories(targetDir);
            Files.copy(file.getInputStream(), targetDir.resolve(savedFileName), StandardCopyOption.REPLACE_EXISTING);
            return savedFileName;
        } catch (IOException e) {
            throw new BusinessException("Failed to store file: " + e.getMessage());
        }
    }

    public List<DocumentResponse> getAllDocuments() {
        if (securityUtils.isAdmin() || securityUtils.isAdjuster()) {
            return documentRepository.findAll()
                    .stream().map(this::mapToResponse).collect(Collectors.toList());
        }
        Long userId = securityUtils.getCurrentUserId();
        return documentRepository.findMyDocuments(userId)
                .stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public DocumentResponse mapToResponse(Document doc) {
        return DocumentResponse.builder()
                .id(doc.getId())
                .fileName(doc.getFileName())
                .originalFileName(doc.getOriginalFileName())
                .contentType(doc.getContentType())
                .fileSize(doc.getFileSize())
                .documentType(doc.getDocumentType())
                .description(doc.getDescription())
                .verified(doc.isVerified())
                .verificationNotes(doc.getVerificationNotes())
                .verifiedAt(doc.getVerifiedAt())
                .claimId(doc.getClaim() != null ? doc.getClaim().getId() : null)
                .policyId(doc.getPolicy() != null ? doc.getPolicy().getId() : null)
                .uploadedBy(AuthService.mapToUserResponse(doc.getUploadedBy()))
                .downloadUrl("/documents/" + doc.getId() + "/download")
                .createdAt(doc.getCreatedAt())
                .build();
    }
}

