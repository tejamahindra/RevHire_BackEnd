package org.example.revhire.dto.response;
import org.example.revhire.enums.DocumentType;
import org.example.revhire.enums.VerificationStatus;
import java.time.LocalDateTime;
public class VerificationDocumentResponse {
    private Long id;
    private DocumentType documentType;
    private String documentUrl;
    private VerificationStatus status;
    private String reviewedBy;
    private LocalDateTime uploadedAt;
    public VerificationDocumentResponse() {
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public DocumentType getDocumentType() {
        return documentType;
    }
    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }
    public String getDocumentUrl() {
        return documentUrl;
    }
    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }
    public VerificationStatus getStatus() {
        return status;
    }
    public void setStatus(VerificationStatus status) {
        this.status = status;
    }
    public String getReviewedBy() {
        return reviewedBy;
    }
    public void setReviewedBy(String reviewedBy) {
        this.reviewedBy = reviewedBy;
    }
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
