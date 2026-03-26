package org.example.revhire.dto.mindbuzz;
import java.util.Map;
public class QuizSubmissionDTO {
    private Long technologyId;
    private Integer level;
    private Map<Long, String> answers;
    public QuizSubmissionDTO() {
    }
    public Long getTechnologyId() {
        return technologyId;
    }
    public void setTechnologyId(Long technologyId) {
        this.technologyId = technologyId;
    }
    public Map<Long, String> getAnswers() {
        return answers;
    }
    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }
    public Integer getLevel() {
        return level;
    }
    public void setLevel(Integer level) {
        this.level = level;
    }
}
