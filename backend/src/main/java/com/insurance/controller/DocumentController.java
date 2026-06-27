package com.insurance.controller;

import com.insurance.dto.response.*;
import com.insurance.enums.DocumentType;
import com.insurance.service.impl.DocumentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.*;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/documents")
@RequiredArgsConstructor
@Tag(name = "Document Management", description = "Upload and manage documents")
public class DocumentController {

    private final DocumentService documentService;

    @PostMapping("/claims/{claimId}/upload")
    @Operation(summary = "Upload document for a claim")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadClaimDocument(
            @PathVariable Long claimId,
            @RequestParam("file") MultipartFile file,
            @RequestParam DocumentType documentType,
            @RequestParam(required = false) String description) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded",
                        documentService.uploadClaimDocument(claimId, file, documentType, description)));
    }

    @PostMapping("/policies/{policyId}/upload")
    @Operation(summary = "Upload document for a policy")
    @PreAuthorize("hasAnyRole('ADMIN','AGENT')")
    public ResponseEntity<ApiResponse<DocumentResponse>> uploadPolicyDocument(
            @PathVariable Long policyId,
            @RequestParam("file") MultipartFile file,
            @RequestParam DocumentType documentType,
            @RequestParam(required = false) String description) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success("Document uploaded",
                        documentService.uploadPolicyDocument(policyId, file, documentType, description)));
    }

    @GetMapping("/claims/{claimId}")
    @Operation(summary = "Get all documents for a claim")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getClaimDocuments(@PathVariable Long claimId) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getClaimDocuments(claimId)));
    }

    @GetMapping("/policies/{policyId}")
    @Operation(summary = "Get all documents for a policy")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getPolicyDocuments(@PathVariable Long policyId) {
        return ResponseEntity.ok(ApiResponse.success(documentService.getPolicyDocuments(policyId)));
    }

    @GetMapping("/{id}/download")
    @Operation(summary = "Download a document")
    public ResponseEntity<Resource> downloadDocument(@PathVariable Long id) {
        Resource resource = documentService.downloadDocument(id);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .body(resource);
    }

    @PatchMapping("/{id}/verify")
    @Operation(summary = "Verify or reject a document")
    @PreAuthorize("hasAnyRole('ADMIN','ADJUSTER')")
    public ResponseEntity<ApiResponse<DocumentResponse>> verifyDocument(
            @PathVariable Long id,
            @RequestParam boolean verified,
            @RequestParam(required = false) String notes) {
        return ResponseEntity.ok(ApiResponse.success("Document verification updated",
                documentService.verifyDocument(id, verified, notes)));
    }

    @GetMapping
    @Operation(summary = "Get all documents (filtered by access)")
    public ResponseEntity<ApiResponse<List<DocumentResponse>>> getAllDocuments() {
        return ResponseEntity.ok(ApiResponse.success(documentService.getAllDocuments()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a document")
    @PreAuthorize("hasAnyRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> deleteDocument(@PathVariable Long id) {
        documentService.deleteDocument(id);
        return ResponseEntity.ok(ApiResponse.success("Document deleted", null));
    }
}

