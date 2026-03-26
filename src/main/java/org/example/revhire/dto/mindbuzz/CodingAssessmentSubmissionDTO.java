package org.example.revhire.dto.mindbuzz;
import java.util.Map;
public class CodingAssessmentSubmissionDTO {
    private Long technologyId;
    private Integer level;
    private Map<Long, String> answers;
    public CodingAssessmentSubmissionDTO() {
    }
    public Long getTechnologyId() {
        return technologyId;
    }
    public void setTechnologyId(Long technologyId) {
        this.technologyId = technologyId;
    }
    public Integer getLevel() {
        return level;
    }
    public void setLevel(Integer level) {
        this.level = level;
    }
    public Map<Long, String> getAnswers() {
        return answers;
    }
    public void setAnswers(Map<Long, String> answers) {
        this.answers = answers;
    }
}
