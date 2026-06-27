package com.insurance.repository;

import com.insurance.entity.ClaimNote;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ClaimNoteRepository extends JpaRepository<ClaimNote, Long> {
    List<ClaimNote> findByClaimIdOrderByCreatedAtDesc(Long claimId);
    List<ClaimNote> findByClaimIdAndNoteType(Long claimId, String noteType);
}
