package org.example.revhire.repository.mindbuzz;
import org.example.revhire.model.User;
import org.example.revhire.model.mindbuzz.CodingSubmission;
import org.example.revhire.model.mindbuzz.Technology;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface CodingSubmissionRepository extends JpaRepository<CodingSubmission, Long> {
    List<CodingSubmission> findByUser(User user);
    boolean existsByUserAndProblem_TechnologyAndProblem_LevelAndResult(User user, Technology tech, Integer level, String result);
}
