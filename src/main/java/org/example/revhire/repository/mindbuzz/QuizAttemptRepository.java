package org.example.revhire.repository.mindbuzz;
import org.example.revhire.model.User;
import org.example.revhire.model.mindbuzz.QuizAttempt;
import org.example.revhire.model.mindbuzz.Technology;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface QuizAttemptRepository extends JpaRepository<QuizAttempt, Long> {
    List<QuizAttempt> findByUser(User user);
    List<QuizAttempt> findByUserAndTechnology(User user, Technology technology);
    List<QuizAttempt> findByUserAndCompletedAtIsNotNullOrderByCompletedAtDesc(User user);
    boolean existsByUserAndTechnologyAndLevelAndPassedTrue(User user, Technology technology, Integer level);
}
