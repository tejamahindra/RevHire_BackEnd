package org.example.revhire.controller;
import org.example.revhire.dto.request.DocumentUploadRequest;
import org.example.revhire.dto.response.ApiResponse;
import org.example.revhire.dto.response.EmployerVerificationDetailResponse;
import org.example.revhire.service.VerificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/verification")
public class EmployerVerificationController {
    private final VerificationService verificationService;
    public EmployerVerificationController(VerificationService verificationService) {
        this.verificationService = verificationService;
    }
    @PostMapping("/upload")
    @PreAuthorize("hasRole('EMPLOYER')")
    public ResponseEntity<ApiResponse<String>> uploadDocuments(@RequestParam Long employerId, @RequestBody List<DocumentUploadRequest> requests) {
        try {
            verificationService.uploadDocuments(employerId, requests);
            return ResponseEntity.ok(ApiResponse.success(null, "Documents uploaded successfully. status: PENDING"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
    @GetMapping("/status/{employerId}")
    public ResponseEntity<ApiResponse<EmployerVerificationDetailResponse>> getStatus(@PathVariable Long employerId) {
        try {
            return ResponseEntity.ok(ApiResponse.success(verificationService.getVerificationStatus(employerId)));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }
}
