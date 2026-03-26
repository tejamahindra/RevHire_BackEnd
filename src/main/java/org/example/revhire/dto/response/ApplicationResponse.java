package org.example.revhire.dto.response;
import org.example.revhire.enums.ApplicationStatus;
import java.time.LocalDateTime;
import java.util.Objects;
public class ApplicationResponse {
    private Long id;
    private Long jobId;
    private String jobTitle;
    private String companyName;
    private String location;
    private Long seekerId;
    private String seekerName;
    private String seekerEmail;
    private Long resumeFileId;
    private String coverLetter;
    private ApplicationStatus status;
    private LocalDateTime appliedAt;
    private String mindBuzzRank;
    private Integer mindBuzzScore;
    private String employerProfileImage;
    private String seekerProfileImage;
    public ApplicationResponse() {
    }
    public ApplicationResponse(Long id, Long jobId, String jobTitle, String companyName, String location,
                               Long seekerId, String seekerName, String seekerEmail, Long resumeFileId, String coverLetter,
                               ApplicationStatus status, LocalDateTime appliedAt, String mindBuzzRank, Integer mindBuzzScore,
                               String employerProfileImage, String seekerProfileImage) {
        this.id = id;
        this.jobId = jobId;
        this.jobTitle = jobTitle;
        this.companyName = companyName;
        this.location = location;
        this.seekerId = seekerId;
        this.seekerName = seekerName;
        this.seekerEmail = seekerEmail;
        this.resumeFileId = resumeFileId;
        this.coverLetter = coverLetter;
        this.status = status;
        this.appliedAt = appliedAt;
        this.mindBuzzRank = mindBuzzRank;
        this.mindBuzzScore = mindBuzzScore;
        this.employerProfileImage = employerProfileImage;
        this.seekerProfileImage = seekerProfileImage;
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public Long getJobId() {
        return jobId;
    }
    public void setJobId(Long jobId) {
        this.jobId = jobId;
    }
    public String getJobTitle() {
        return jobTitle;
    }
    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }
    public String getCompanyName() {
        return companyName;
    }
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    public String getLocation() {
        return location;
    }
    public void setLocation(String location) {
        this.location = location;
    }
    public Long getSeekerId() {
        return seekerId;
    }
    public void setSeekerId(Long seekerId) {
        this.seekerId = seekerId;
    }
    public String getSeekerName() {
        return seekerName;
    }
    public void setSeekerName(String seekerName) {
        this.seekerName = seekerName;
    }
    public String getSeekerEmail() {
        return seekerEmail;
    }
    public void setSeekerEmail(String seekerEmail) {
        this.seekerEmail = seekerEmail;
    }
    public Long getResumeFileId() {
        return resumeFileId;
    }
    public void setResumeFileId(Long resumeFileId) {
        this.resumeFileId = resumeFileId;
    }
    public String getCoverLetter() {
        return coverLetter;
    }
    public void setCoverLetter(String coverLetter) {
        this.coverLetter = coverLetter;
    }
    public ApplicationStatus getStatus() {
        return status;
    }
    public void setStatus(ApplicationStatus status) {
        this.status = status;
    }
    public LocalDateTime getAppliedAt() {
        return appliedAt;
    }
    public void setAppliedAt(LocalDateTime appliedAt) {
        this.appliedAt = appliedAt;
    }
    public String getMindBuzzRank() {
        return mindBuzzRank;
    }
    public void setMindBuzzRank(String mindBuzzRank) {
        this.mindBuzzRank = mindBuzzRank;
    }
    public Integer getMindBuzzScore() {
        return mindBuzzScore;
    }
    public void setMindBuzzScore(Integer mindBuzzScore) {
        this.mindBuzzScore = mindBuzzScore;
    }
    public String getEmployerProfileImage() {
        return employerProfileImage;
    }
    public void setEmployerProfileImage(String employerProfileImage) {
        this.employerProfileImage = employerProfileImage;
    }
    public String getSeekerProfileImage() {
        return seekerProfileImage;
    }
    public void setSeekerProfileImage(String seekerProfileImage) {
        this.seekerProfileImage = seekerProfileImage;
    }
    @Override
    public boolean equals(Object o) {
        if (this == o)
            return true;
        if (o == null || getClass() != o.getClass())
            return false;
        ApplicationResponse that = (ApplicationResponse) o;
        return Objects.equals(id, that.id);
    }
    @Override
    public int hashCode() {
        return Objects.hash(id);
    }
    @Override
    public String toString() {
        return "ApplicationResponse{" +
                "id=" + id +
                ", jobTitle='" + jobTitle + '\'' +
                ", seekerName='" + seekerName + '\'' +
                ", status=" + status +
                '}';
    }
}
