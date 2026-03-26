package org.example.revhire.dto.mindbuzz;
import java.util.List;
public class UserRankingDTO {
    private Long userId;
    private String userName;
    private Integer totalScore;
    private String mindBuzzRank;
    private List<TechnologyScoreDTO> technologyScores;
    public UserRankingDTO() {
    }
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public String getUserName() {
        return userName;
    }
    public void setUserName(String userName) {
        this.userName = userName;
    }
    public Integer getTotalScore() {
        return totalScore;
    }
    public void setTotalScore(Integer totalScore) {
        this.totalScore = totalScore;
    }
    public String getMindBuzzRank() {
        return mindBuzzRank;
    }
    public void setMindBuzzRank(String mindBuzzRank) {
        this.mindBuzzRank = mindBuzzRank;
    }
    public List<TechnologyScoreDTO> getTechnologyScores() {
        return technologyScores;
    }
    public void setTechnologyScores(List<TechnologyScoreDTO> technologyScores) {
        this.technologyScores = technologyScores;
    }
}
