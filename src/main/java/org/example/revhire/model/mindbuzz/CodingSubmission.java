package org.example.revhire.model.mindbuzz;
import jakarta.persistence.*;
import org.example.revhire.model.BaseEntity;
import org.example.revhire.model.User;
import java.time.LocalDateTime;
@Entity
@Table(name = "coding_submissions")
public class CodingSubmission extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "problem_id", nullable = false)
    private CodingProblem problem;
    @Column(columnDefinition = "TEXT")
    private String submittedCode;
    private String result;
    private Integer scoreEarned;
    private LocalDateTime submittedAt;
    public CodingSubmission() {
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
    public CodingProblem getProblem() {
        return problem;
    }
    public void setProblem(CodingProblem problem) {
        this.problem = problem;
    }
    public String getSubmittedCode() {
        return submittedCode;
    }
    public void setSubmittedCode(String submittedCode) {
        this.submittedCode = submittedCode;
    }
    public String getResult() {
        return result;
    }
    public void setResult(String result) {
        this.result = result;
    }
    public Integer getScoreEarned() {
        return scoreEarned;
    }
    public void setScoreEarned(Integer scoreEarned) {
        this.scoreEarned = scoreEarned;
    }
    public LocalDateTime getSubmittedAt() {
        return submittedAt;
    }
    public void setSubmittedAt(LocalDateTime submittedAt) {
        this.submittedAt = submittedAt;
    }
}
