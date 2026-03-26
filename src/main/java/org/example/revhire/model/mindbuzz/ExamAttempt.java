package org.example.revhire.model.mindbuzz;
import jakarta.persistence.*;
import org.example.revhire.model.BaseEntity;
import org.example.revhire.model.User;
import java.time.LocalDateTime;
@Entity
@Table(name = "exam_attempts")
public class ExamAttempt extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technology_id", nullable = false)
    private Technology technology;
    private Integer score;
    private Integer totalQuestions;
    private Double percentage;
    private Boolean passed;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private boolean cameraAccessGranted;
    private String proctoringStatus;
    public ExamAttempt() {
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
    }
    public Technology getTechnology() {
        return technology;
    }
    public void setTechnology(Technology technology) {
        this.technology = technology;
    }
    public Integer getScore() {
        return score;
    }
    public void setScore(Integer score) {
        this.score = score;
    }
    public Integer getTotalQuestions() {
        return totalQuestions;
    }
    public void setTotalQuestions(Integer totalQuestions) {
        this.totalQuestions = totalQuestions;
    }
    public Double getPercentage() {
        return percentage;
    }
    public void setPercentage(Double percentage) {
        this.percentage = percentage;
    }
    public Boolean getPassed() {
        return passed;
    }
    public void setPassed(Boolean passed) {
        this.passed = passed;
    }
    public LocalDateTime getStartedAt() {
        return startedAt;
    }
    public void setStartedAt(LocalDateTime startedAt) {
        this.startedAt = startedAt;
    }
    public LocalDateTime getCompletedAt() {
        return completedAt;
    }
    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }
    public boolean isCameraAccessGranted() {
        return cameraAccessGranted;
    }
    public void setCameraAccessGranted(boolean cameraAccessGranted) {
        this.cameraAccessGranted = cameraAccessGranted;
    }
    public String getProctoringStatus() {
        return proctoringStatus;
    }
    public void setProctoringStatus(String proctoringStatus) {
        this.proctoringStatus = proctoringStatus;
    }
}
