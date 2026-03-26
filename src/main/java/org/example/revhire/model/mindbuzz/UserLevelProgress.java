package org.example.revhire.model.mindbuzz;
import jakarta.persistence.*;
import org.example.revhire.model.User;
import java.time.LocalDateTime;
@Entity
@Table(name = "user_level_progress")
public class UserLevelProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "technology_id", nullable = false)
    private Technology technology;
    @Column(nullable = false)
    private Integer highestLevelReached;
    @Column(nullable = false)
    private LocalDateTime updatedAt;
    public UserLevelProgress() {
        this.highestLevelReached = 1;
        this.updatedAt = LocalDateTime.now();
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
    public Integer getHighestLevelReached() {
        return highestLevelReached;
    }
    public void setHighestLevelReached(Integer highestLevelReached) {
        this.highestLevelReached = highestLevelReached;
    }
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
