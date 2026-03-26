package org.example.revhire.repository;
import org.example.revhire.model.VerificationHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface VerificationHistoryRepository extends JpaRepository<VerificationHistory, Long> {
    List<VerificationHistory> findAllByOrderByReviewedAtDesc();
    List<VerificationHistory> findByCompanyNameContainingIgnoreCase(String companyName);
}
