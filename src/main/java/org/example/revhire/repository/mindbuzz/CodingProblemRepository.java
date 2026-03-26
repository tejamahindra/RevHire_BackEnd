package org.example.revhire.repository.mindbuzz;
import org.example.revhire.model.mindbuzz.CodingProblem;
import org.example.revhire.model.mindbuzz.Technology;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface CodingProblemRepository extends JpaRepository<CodingProblem, Long> {
    List<CodingProblem> findByTechnology(Technology technology);
    List<CodingProblem> findByTechnologyAndLevel(Technology technology, Integer level);
}
