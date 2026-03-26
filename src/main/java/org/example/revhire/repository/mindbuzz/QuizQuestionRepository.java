package org.example.revhire.repository.mindbuzz;
import org.example.revhire.model.mindbuzz.QuizQuestion;
import org.example.revhire.model.mindbuzz.Technology;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface QuizQuestionRepository extends JpaRepository<QuizQuestion, Long> {
    List<QuizQuestion> findByTechnology(Technology technology);
    List<QuizQuestion> findByTechnologyAndLevel(Technology technology, Integer level);
}
