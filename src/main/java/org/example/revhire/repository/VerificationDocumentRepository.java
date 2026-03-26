package org.example.revhire.repository;
import org.example.revhire.enums.VerificationStatus;
import org.example.revhire.model.VerificationDocument;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
@Repository
public interface VerificationDocumentRepository extends JpaRepository<VerificationDocument, Long> {
    List<VerificationDocument> findByEmployerUserId(Long userId);
    List<VerificationDocument> findByStatus(VerificationStatus status);
}
