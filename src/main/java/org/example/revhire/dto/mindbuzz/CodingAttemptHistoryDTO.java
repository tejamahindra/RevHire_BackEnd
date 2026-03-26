package org.example.revhire.dto.mindbuzz;
import java.time.LocalDateTime;
public class CodingAttemptHistoryDTO {
    private Long id;
    private String technologyName;
    private String problemTitle;
    private Integer level;
    private Integer scoreEarned;
    private String result;
    private LocalDateTime submittedAt;
    public CodingAttemptHistoryDTO() {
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
    public String getProblemTitle() {
        return problemTitle;
    }
    public void setProblemTitle(String problemTitle) {
        this.problemTitle = problemTitle;
    }
    public Integer getLevel() {
        return level;
    }
    public void setLevel(Integer level) {
        this.level = level;
    }
    public Integer getScoreEarned() {
        return scoreEarned;
    }
    public void setScoreEarned(Integer scoreEarned) {
        this.scoreEarned = scoreEarned;
    }
    public String getResult() {
        return result;
    }
    public void setResult(String result) {
        this.result = result;
    }
    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}
