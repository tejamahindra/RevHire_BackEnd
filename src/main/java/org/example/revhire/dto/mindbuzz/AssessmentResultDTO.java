package org.example.revhire.dto.mindbuzz;
public class AssessmentResultDTO {
    private Integer score;
    private Integer totalQuestions;
    private Integer correctCount;
    private Double percentage;
    private Boolean passed;
    public AssessmentResultDTO() {
    }
    public AssessmentResultDTO(Integer score, Integer totalQuestions, Integer correctCount, Double percentage,
                               Boolean passed) {
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.correctCount = correctCount;
        this.percentage = percentage;
        this.passed = passed;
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
    public Integer getCorrectCount() {
        return correctCount;
    }
    public void setCorrectCount(Integer correctCount) {
        this.correctCount = correctCount;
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
}
