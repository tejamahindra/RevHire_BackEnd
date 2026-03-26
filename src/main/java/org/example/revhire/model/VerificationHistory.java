package org.example.revhire.model;
import jakarta.persistence.*;
import org.example.revhire.enums.VerificationStatus;
import java.time.LocalDateTime;
@Entity
@Table(name = "verification_history")
public class VerificationHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    private Long employerId;
    private String companyName;
    @Enumerated(EnumType.STRING)
    private VerificationStatus status;
    private String reviewedByName;
    private LocalDateTime reviewedAt;
    @Column(length = 500)
    private String remarks;
    public VerificationHistory() {}
    @PrePersist
    protected void onCreate() {
        reviewedAt = LocalDateTime.now();
    }
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getEmployerId() { return employerId; }
    public void setEmployerId(Long employerId) { this.employerId = employerId; }
    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }
    public VerificationStatus getStatus() { return status; }
    public void setStatus(VerificationStatus status) { this.status = status; }
    public String getReviewedByName() { return reviewedByName; }
    public void setReviewedByName(String reviewedByName) { this.reviewedByName = reviewedByName; }
    public LocalDateTime getReviewedAt() { return reviewedAt; }
    public void setReviewedAt(LocalDateTime reviewedAt) { this.reviewedAt = reviewedAt; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
