package org.example.revhire.repository.mindbuzz;
import org.example.revhire.model.User;
import org.example.revhire.model.mindbuzz.ExamAttempt;
import org.example.revhire.model.mindbuzz.Technology;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface ExamAttemptRepository extends JpaRepository<ExamAttempt, Long> {
    List<ExamAttempt> findByUser(User user);
    List<ExamAttempt> findByUserAndTechnology(User user, Technology technology);
    List<ExamAttempt> findByUserAndCompletedAtIsNotNullOrderByCompletedAtDesc(User user);
    boolean existsByUserAndTechnologyAndPassedTrue(User user, Technology technology);
}
