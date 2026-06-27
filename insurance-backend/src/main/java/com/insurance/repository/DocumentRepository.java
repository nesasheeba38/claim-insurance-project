package com.insurance.repository;

import com.insurance.entity.Document;
import com.insurance.enums.DocumentType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DocumentRepository extends JpaRepository<Document, Long> {
    List<Document> findByClaimId(Long claimId);
    List<Document> findByPolicyId(Long policyId);
    Page<Document> findByUploadedById(Long userId, Pageable pageable);
    List<Document> findByClaimIdAndDocumentType(Long claimId, DocumentType type);
    List<Document> findByClaimIdAndVerifiedFalse(Long claimId);
    long countByClaimId(Long claimId);

    @Query("SELECT d FROM Document d WHERE d.uploadedBy.id = :userId OR " +
           "(d.claim IS NOT NULL AND d.claim.customer.id = :userId) OR " +
           "(d.policy IS NOT NULL AND d.policy.customer.id = :userId)")
    List<Document> findMyDocuments(@Param("userId") Long userId);
}

