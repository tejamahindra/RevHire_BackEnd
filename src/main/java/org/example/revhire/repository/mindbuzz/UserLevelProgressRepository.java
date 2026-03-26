package org.example.revhire.repository.mindbuzz;
import org.example.revhire.model.User;
import org.example.revhire.model.mindbuzz.Technology;
import org.example.revhire.model.mindbuzz.UserLevelProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;
@Repository
public interface UserLevelProgressRepository extends JpaRepository<UserLevelProgress, Long> {
    Optional<UserLevelProgress> findByUserAndTechnology(User user, Technology technology);
    java.util.List<UserLevelProgress> findByUser(User user);
}
