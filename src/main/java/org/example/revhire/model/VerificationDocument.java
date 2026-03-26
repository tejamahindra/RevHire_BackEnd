package org.example.revhire.model;
import jakarta.persistence.*;
import org.example.revhire.enums.DocumentType;
import org.example.revhire.enums.VerificationStatus;
import java.time.LocalDateTime;
@Entity
@Table(name = "verification_documents")
public class VerificationDocument extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "employer_id", nullable = false)
    private Employer employer;
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String documentUrl;
    @Enumerated(EnumType.STRING)
    private DocumentType documentType;
    @Enumerated(EnumType.STRING)
    private VerificationStatus status = VerificationStatus.PENDING;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by")
    private User reviewedBy;
    private LocalDateTime uploadedAt = LocalDateTime.now();
    public VerificationDocument() {
    }
    public VerificationDocument(Long id, Employer employer, String documentUrl, DocumentType documentType, VerificationStatus status, User reviewedBy, LocalDateTime uploadedAt) {
        this.id = id;
        this.employer = employer;
        this.documentUrl = documentUrl;
        this.documentType = documentType;
        this.status = status;
        this.reviewedBy = reviewedBy;
        this.uploadedAt = uploadedAt;
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Employer getEmployer() {
        return employer;
    }
    public void setEmployer(Employer employer) {
        this.employer = employer;
    }
    public String getDocumentUrl() {
        return documentUrl;
    }
    public void setDocumentUrl(String documentUrl) {
        this.documentUrl = documentUrl;
    }
    public DocumentType getDocumentType() {
        return documentType;
    }
    public void setDocumentType(DocumentType documentType) {
        this.documentType = documentType;
    }
    public VerificationStatus getStatus() {
        return status;
    }
    public void setStatus(VerificationStatus status) {
        this.status = status;
    }
    public User getReviewedBy() {
        return reviewedBy;
    }
    public void setReviewedBy(User reviewedBy) {
        this.reviewedBy = reviewedBy;
    }
    public LocalDateTime getUploadedAt() {
        return uploadedAt;
    }
    public void setUploadedAt(LocalDateTime uploadedAt) {
        this.uploadedAt = uploadedAt;
    }
}
