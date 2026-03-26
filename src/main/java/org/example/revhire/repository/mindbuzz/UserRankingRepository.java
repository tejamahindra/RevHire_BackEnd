package org.example.revhire.repository.mindbuzz;
import org.example.revhire.model.mindbuzz.UserRanking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
@Repository
public interface UserRankingRepository extends JpaRepository<UserRanking, Long> {
}
