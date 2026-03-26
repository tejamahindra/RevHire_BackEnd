package org.example.revhire.model.mindbuzz;
import jakarta.persistence.*;
import org.example.revhire.model.User;
@Entity
@Table(name = "user_rankings")
public class UserRanking {
    @Id
    private Long userId;
    @OneToOne(fetch = FetchType.LAZY)
    @MapsId
    @JoinColumn(name = "user_id")
    private User user;
    private Integer totalScore = 0;
    private String mindBuzzRank = "Beginner";
    public UserRanking() {
    }
    public Long getUserId() {
        return userId;
    }
    public void setUserId(Long userId) {
        this.userId = userId;
    }
    public User getUser() {
        return user;
    }
    public void setUser(User user) {
        this.user = user;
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
}
