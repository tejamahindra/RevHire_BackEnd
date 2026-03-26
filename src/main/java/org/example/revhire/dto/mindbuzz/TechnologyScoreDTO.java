package org.example.revhire.dto.mindbuzz;
public class TechnologyScoreDTO {
    private String technologyName;
    private Integer totalScore;
    private Integer highestLevelReached;
    public TechnologyScoreDTO() {
    }
    public TechnologyScoreDTO(String technologyName, Integer totalScore, Integer highestLevelReached) {
        this.technologyName = technologyName;
        this.totalScore = totalScore;
        this.highestLevelReached = highestLevelReached;
    }
    public String getTechnologyName() {
        return technologyName;
    }
    public void setTechnologyName(String technologyName) {
        this.technologyName = technologyName;
    }
    public Integer getTotalScore() {
        return totalScore;
    }
    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }
    public Integer getHighestLevelReached() {
        return highestLevelReached;
    }
    public void setHighestLevelReached(Integer highestLevelReached) {
        this.highestLevelReached = highestLevelReached;
    }
}
