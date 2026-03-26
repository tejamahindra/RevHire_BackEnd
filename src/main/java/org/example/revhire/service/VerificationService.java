package org.example.revhire.service;
import org.example.revhire.dto.response.EmployerVerificationDetailResponse;
import java.util.List;
public interface VerificationService {
    void uploadDocuments(Long employerId, List<org.example.revhire.dto.request.DocumentUploadRequest> requests);
    EmployerVerificationDetailResponse getVerificationStatus(Long employerId);
    List<EmployerVerificationDetailResponse> getAdminQueue();
    void startReview(Long adminId, Long employerId);
    void completeReview(Long adminId, Long employerId, org.example.revhire.enums.VerificationStatus status);
    List<org.example.revhire.model.VerificationHistory> getHistory();
    List<org.example.revhire.model.VerificationHistory> searchHistory(String companyName);
}
