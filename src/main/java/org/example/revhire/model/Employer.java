package org.example.revhire.model;
import jakarta.persistence.*;
import org.example.revhire.enums.VerificationStatus;
import java.time.LocalDateTime;
@Entity
@Table(name = "employers")
public class Employer extends BaseEntity {
    @Id
    private Long userId;
    private String companyName;
    private String industry;
    private String companySize;
    @Column(columnDefinition = "TEXT")
    private String description;
    private String website;
    private String location;
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
    @Enumerated(EnumType.STRING)
    private VerificationStatus verificationStatus = VerificationStatus.NOT_VERIFIED;
    private Boolean isVerified = false;
    private LocalDateTime verifiedAt;
    private Boolean isCertified = false;
    private LocalDateTime certifiedAt;
    public Employer() {
    }
    public Employer(Long userId, String companyName, String industry, String companySize, String description,
                    String website, String location, User user) {
        this.userId = userId;
        this.companyName = companyName;
        this.industry = industry;
        this.companySize = companySize;
        this.description = description;
        this.website = website;
        this.location = location;
        this.user = user;
    }
    public Employer(Long userId, String companyName, String industry, String companySize, String description,
                    String website, String location, User user, VerificationStatus verificationStatus, Boolean isVerified, LocalDateTime verifiedAt) {
        this.userId = userId;
        this.companyName = companyName;
        this.industry = industry;
        this.companySize = companySize;
        this.description = description;
        this.website = website;
        this.location = location;
        this.user = user;
        this.verificationStatus = verificationStatus;
        this.isVerified = isVerified;
        this.verifiedAt = verifiedAt;
    }
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public String getCompanyName() {
        return companyName;
    }
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    public String getIndustry() {
        return industry;
    }
    public void setIndustry(String industry) {
        this.industry = industry;
    }
    public String getCompanySize() {
        return companySize;
    }
    public void setCompanySize(String companySize) {
        this.companySize = companySize;
    }
    public String getDescription() {
        return description;
    }
    public void setDescription(String description) {
        this.description = description;
    }
    public String getWebsite() {
        return website;
    }
    public void setWebsite(String website) {
        this.website = website;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }
    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
    public Boolean getIsVerified() {
        return isVerified;
    }
    public void setIsVerified(Boolean isVerified) {
        this.isVerified = isVerified;
    }
    public LocalDateTime getVerifiedAt() {
        return verifiedAt;
    }
    public void setVerifiedAt(LocalDateTime verifiedAt) {
        this.verifiedAt = verifiedAt;
    }
    public Boolean getIsCertified() {
        return isCertified;
    }
    public void setIsCertified(Boolean isCertified) {
        this.isCertified = isCertified;
    }
    public LocalDateTime getCertifiedAt() {
        return certifiedAt;
    }
    public void setCertifiedAt(LocalDateTime certifiedAt) {
        this.certifiedAt = certifiedAt;
    }
}
