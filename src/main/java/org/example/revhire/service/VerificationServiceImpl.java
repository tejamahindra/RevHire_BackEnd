package org.example.revhire.service;
import org.example.revhire.dto.request.DocumentUploadRequest;
import org.example.revhire.dto.response.EmployerVerificationDetailResponse;
import org.example.revhire.enums.VerificationStatus;
import org.example.revhire.model.Employer;
import org.example.revhire.model.User;
import org.example.revhire.model.VerificationDocument;
import org.example.revhire.model.VerificationHistory;
import org.example.revhire.repository.EmployerRepository;
import org.example.revhire.repository.UserRepository;
import org.example.revhire.repository.VerificationDocumentRepository;
import org.example.revhire.repository.VerificationHistoryRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;
@Service
@Transactional
public class VerificationServiceImpl implements VerificationService {
    private final EmployerRepository employerRepository;
    private final VerificationDocumentRepository documentRepository;
    private final UserRepository userRepository;
    private final NotificationService notificationService;
    private final EmailService emailService;
    private final VerificationHistoryRepository historyRepository;
    public VerificationServiceImpl(EmployerRepository employerRepository,
                                   VerificationDocumentRepository documentRepository,
                                   UserRepository userRepository,
                                   NotificationService notificationService,
                                   EmailService emailService,
                                   VerificationHistoryRepository historyRepository) {
        this.employerRepository = employerRepository;
        this.documentRepository = documentRepository;
        this.userRepository = userRepository;
        this.notificationService = notificationService;
        this.emailService = emailService;
        this.historyRepository = historyRepository;
    }
    @Override
    @Transactional
    public void uploadDocuments(Long employerId, List<DocumentUploadRequest> requests) {
        Employer employer = employerRepository.findById(employerId)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        if (employer.getVerificationStatus() == VerificationStatus.PENDING || 
            employer.getVerificationStatus() == VerificationStatus.IN_REVIEW) {
            throw new RuntimeException("You already have an active verification request");
        }
        if (requests.isEmpty() || requests.size() > 4) {
            throw new RuntimeException("Minimum 1 and Maximum 4 documents allowed");
        }
        List<VerificationDocument> existing = documentRepository.findByEmployerUserId(employerId);
        documentRepository.deleteAll(existing);
        List<VerificationDocument> docs = requests.stream().map(req -> {
            VerificationDocument doc = new VerificationDocument();
            doc.setEmployer(employer);
            doc.setDocumentType(req.getType());
            doc.setDocumentUrl(req.getDocumentUrl());
            doc.setStatus(VerificationStatus.PENDING);
            return doc;
        }).collect(Collectors.toList());
        documentRepository.saveAll(docs);
        employer.setVerificationStatus(VerificationStatus.PENDING);
        employerRepository.save(employer);
        List<User> admins = userRepository.findByRole(org.example.revhire.enums.Role.ADMIN);
        System.out.println("DEBUG: Verification Upload - Found " + admins.size() + " admins to notify.");
        for (User admin : admins) {
            notificationService.createNotification(
                admin.getId(), 
                "Employer " + employer.getCompanyName() + " has submitted documents for verification.", 
                "VERIFICATION_REQUEST"
            );
            System.out.println("DEBUG: Notified Admin ID: " + admin.getId());
        }
    }
    @Override
    public EmployerVerificationDetailResponse getVerificationStatus(Long employerId) {
        Employer employer = employerRepository.findById(employerId)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        List<VerificationDocument> docs = documentRepository.findByEmployerUserId(employerId);
        EmployerVerificationDetailResponse res = new EmployerVerificationDetailResponse();
        res.setEmployerId(employerId);
        res.setCompanyName(employer.getCompanyName());
        res.setVerificationStatus(employer.getVerificationStatus());
        res.setDocuments(docs.stream().map(this::mapToDocResponse).collect(Collectors.toList()));
        return res;
    }
    @Override
    @Transactional
    public void startReview(Long adminId, Long employerId) {
        Employer employer = employerRepository.findById(employerId)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        if (employer.getVerificationStatus() != VerificationStatus.PENDING && 
            employer.getVerificationStatus() != VerificationStatus.VERIFIED &&
            employer.getVerificationStatus() != VerificationStatus.IN_REVIEW) {
            throw new RuntimeException("Employer is not in a reviewable status (PENDING, VERIFIED, or IN_REVIEW)");
        }
        if (employer.getVerificationStatus() == VerificationStatus.IN_REVIEW) {
            List<VerificationDocument> docs = documentRepository.findByEmployerUserId(employerId);
            if (!docs.isEmpty() && docs.get(0).getReviewedBy() != null && !docs.get(0).getReviewedBy().getId().equals(adminId)) {
                throw new RuntimeException("This request is already being reviewed by another admin: " + docs.get(0).getReviewedBy().getName());
            }
        }
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        employer.setVerificationStatus(VerificationStatus.IN_REVIEW);
        employerRepository.save(employer);
        List<VerificationDocument> docs = documentRepository.findByEmployerUserId(employerId);
        for (VerificationDocument doc : docs) {
            doc.setStatus(VerificationStatus.IN_REVIEW);
            doc.setReviewedBy(admin);
        }
        documentRepository.saveAll(docs);
    }
    @Override
    @Transactional
    public void completeReview(Long adminId, Long employerId, VerificationStatus status) {
        Employer employer = employerRepository.findById(employerId)
                .orElseThrow(() -> new RuntimeException("Employer not found"));
        if (employer.getVerificationStatus() != VerificationStatus.IN_REVIEW &&
            employer.getVerificationStatus() != VerificationStatus.VERIFIED) {
            throw new RuntimeException("Employer is not currently IN_REVIEW or VERIFIED");
        }
        List<VerificationDocument> docs = documentRepository.findByEmployerUserId(employerId);
        if (!docs.isEmpty() && (docs.get(0).getReviewedBy() == null || !docs.get(0).getReviewedBy().getId().equals(adminId))) {
            throw new RuntimeException("This request is being reviewed by another admin");
        }
        User admin = userRepository.findById(adminId)
                .orElseThrow(() -> new RuntimeException("Admin not found"));
        employer.setVerificationStatus(status);
        boolean approved = (status == VerificationStatus.VERIFIED || status == VerificationStatus.CERTIFIED);
        employer.setIsVerified(approved);
        employer.setIsCertified(status == VerificationStatus.CERTIFIED);
        if (approved) {
            employer.setVerifiedAt(LocalDateTime.now());
            if (status == VerificationStatus.CERTIFIED) {
                employer.setCertifiedAt(LocalDateTime.now());
            }
        } else if (status == VerificationStatus.REJECTED) {
            employer.setIsCertified(false);
            employer.setCertifiedAt(null);
        }
        employerRepository.save(employer);
        for (VerificationDocument doc : docs) {
            doc.setStatus(status);
        }
        documentRepository.saveAll(docs);
        String statusText = status.toString().replace("_", " ");
        String message = "Your company verification request has been " + statusText + ".";
        System.out.println("DEBUG: Notifying Employer ID: " + employerId + " - Status: " + statusText);
        notificationService.createNotification(employerId, message, "VERIFICATION_RESULT");
        try {
            VerificationHistory history = new VerificationHistory();
            history.setEmployerId(employerId);
            history.setCompanyName(employer.getCompanyName());
            history.setStatus(status);
            history.setReviewedByName(admin.getName());
            historyRepository.save(history);
            System.out.println("DEBUG: Verification history record saved for " + employer.getCompanyName());
        } catch (Exception e) {
            System.err.println("ERROR: Failed to save verification history: " + e.getMessage());
        }
        String em = employer.getUser().getEmail();
        System.out.println("DEBUG: Sending verification email to: " + em);
        String subject = "RevHire: Verification Update for " + employer.getCompanyName();
        String heading = "Verification " + (approved ? "Approved" : "Update");
        String body = "Hello,\n\nYour account verification at RevHire has been processed. Result: **" + statusText + "**.\n\n";
        if (status == VerificationStatus.CERTIFIED) {
            body += "Congratulations! Your company is now Premium Certified.";
        } else if (status == VerificationStatus.VERIFIED) {
            body += "Your company is now standard verified.";
        } else if (status == VerificationStatus.REJECTED) {
            body += "Please log in to your dashboard to see the requirements and re-submit your documents.";
        }
        emailService.sendNotificationEmailQuietly(employer.getUser().getEmail(), subject, heading, body);
    }
    @Override
    public List<EmployerVerificationDetailResponse> getAdminQueue() {
        return employerRepository.findAll().stream()
                .filter(e -> e.getVerificationStatus() == VerificationStatus.PENDING || 
                             e.getVerificationStatus() == VerificationStatus.IN_REVIEW ||
                             e.getVerificationStatus() == VerificationStatus.VERIFIED)
                .map(e -> {
                    EmployerVerificationDetailResponse res = new EmployerVerificationDetailResponse();
                    res.setEmployerId(e.getUserId());
                    res.setCompanyName(e.getCompanyName());
                    res.setVerificationStatus(e.getVerificationStatus());
                    List<VerificationDocument> docs = documentRepository.findByEmployerUserId(e.getUserId());
                    res.setDocuments(docs.stream().map(this::mapToDocResponse).collect(Collectors.toList()));
                    return res;
                })
                .collect(Collectors.toList());
    }
    private org.example.revhire.dto.response.VerificationDocumentResponse mapToDocResponse(VerificationDocument doc) {
        org.example.revhire.dto.response.VerificationDocumentResponse r = new org.example.revhire.dto.response.VerificationDocumentResponse();
        r.setId(doc.getId());
        r.setDocumentType(doc.getDocumentType());
        r.setDocumentUrl(doc.getDocumentUrl());
        r.setStatus(doc.getStatus());
        r.setUploadedAt(doc.getUploadedAt());
        return r;
    }
    @Override
    public List<VerificationHistory> getHistory() {
        return historyRepository.findAllByOrderByReviewedAtDesc();
    }
    @Override
    public List<VerificationHistory> searchHistory(String companyName) {
        return historyRepository.findByCompanyNameContainingIgnoreCase(companyName);
    }
}
