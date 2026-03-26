package org.example.revhire.repository.mindbuzz;
import org.example.revhire.model.User;
import org.example.revhire.model.mindbuzz.Technology;
import org.example.revhire.model.mindbuzz.TechnologyScore;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;
@Repository
public interface TechnologyScoreRepository extends JpaRepository<TechnologyScore, Long> {
    List<TechnologyScore> findByUser(User user);
    Optional<TechnologyScore> findByUserAndTechnology(User user, Technology technology);
}
