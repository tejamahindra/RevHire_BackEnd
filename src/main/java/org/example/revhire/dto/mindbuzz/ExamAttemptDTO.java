package org.example.revhire.dto.mindbuzz;
import java.time.LocalDateTime;
public class ExamAttemptDTO {
    private Long id;
    private String technologyName;
    private Integer score;
    private Integer totalQuestions;
    private LocalDateTime startedAt;
    private LocalDateTime completedAt;
    private String proctoringStatus;
    public ExamAttemptDTO() {
    }
    public Long getId() {
        return id;
    }
    public void setId(Long id) {
        this.id = id;
    }
    public String getTechnologyName() {
        return technologyName;
    }
    public void setTechnologyName(String technologyName) {
        this.technologyName = technologyName;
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
    public String getProctoringStatus() {
        return proctoringStatus;
    }
    public void setProctoringStatus(String proctoringStatus) {
        this.proctoringStatus = proctoringStatus;
    }
}
