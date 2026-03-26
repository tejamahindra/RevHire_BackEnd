package org.example.revhire.dto.response;
import org.example.revhire.enums.VerificationStatus;
import java.util.List;
public class EmployerVerificationDetailResponse {
    private Long employerId;
    private String companyName;
    private VerificationStatus verificationStatus;
    private List<VerificationDocumentResponse> documents;
    public EmployerVerificationDetailResponse() {
    }
    public Long getEmployerId() {
        return employerId;
    }
    public void setEmployerId(Long employerId) {
        this.employerId = employerId;
    }
    public String getCompanyName() {
        return companyName;
    }
    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
    public VerificationStatus getVerificationStatus() {
        return verificationStatus;
    }
    public void setVerificationStatus(VerificationStatus verificationStatus) {
        this.verificationStatus = verificationStatus;
    }
    public List<VerificationDocumentResponse> getDocuments() {
        return documents;
    }
    public void setDocuments(List<VerificationDocumentResponse> documents) {
        this.documents = documents;
    }
}
