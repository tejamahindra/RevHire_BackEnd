package org.example.revhire.controller;
import org.example.revhire.dto.response.ApiResponse;
import org.example.revhire.dto.response.EmployerVerificationDetailResponse;
import org.example.revhire.dto.response.UserResponse;
import org.example.revhire.enums.Role;
import org.example.revhire.service.UserService;
import org.example.revhire.service.VerificationService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/admin/verification")
public class AdminVerificationController {
    private final VerificationService verificationService;
    private final UserService userService;
    public AdminVerificationController(VerificationService verificationService, UserService userService) {
        this.verificationService = verificationService;
        this.userService = userService;
    }
    @GetMapping("/queue")
    public ResponseEntity<ApiResponse<List<EmployerVerificationDetailResponse>>> getAdminQueue() {
        return ResponseEntity.ok(ApiResponse.success(verificationService.getAdminQueue()));
    }
    @PostMapping("/review/start")
    public ResponseEntity<ApiResponse<Void>> startReview(@RequestParam Long adminId, @RequestParam Long employerId) {
        verificationService.startReview(adminId, employerId);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
    @PostMapping("/review/complete")
    public ResponseEntity<ApiResponse<Void>> completeReview(@RequestParam Long adminId, @RequestParam Long employerId, @RequestParam org.example.revhire.enums.VerificationStatus status) {
        verificationService.completeReview(adminId, employerId, status);
        return ResponseEntity.ok(ApiResponse.success(null));
    }
    @GetMapping("/history")
    public ResponseEntity<ApiResponse<List<org.example.revhire.model.VerificationHistory>>> getHistory() {
        return ResponseEntity.ok(ApiResponse.success(verificationService.getHistory()));
    }
    @GetMapping("/history/search")
    public ResponseEntity<ApiResponse<List<org.example.revhire.model.VerificationHistory>>> searchHistory(@RequestParam String companyName) {
        return ResponseEntity.ok(ApiResponse.success(verificationService.searchHistory(companyName)));
    }
    @GetMapping("/users")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {
        return ResponseEntity.ok(ApiResponse.success(userService.getAllUsers()));
    }
    @PutMapping("/users/{userId}/promote")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> promoteToAdmin(@PathVariable Long userId, @AuthenticationPrincipal UserDetails adminDetails) {
        userService.updateUserRole(userId, Role.ADMIN, adminDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(null, "User promoted to Admin successfully"));
    }
    @PostMapping("/create-admin")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> createAdmin(@RequestParam String name, @RequestParam String email, @RequestParam String password, @AuthenticationPrincipal UserDetails adminDetails) {
        userService.createAdmin(name, email, password, adminDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(null, "New Admin created successfully"));
    }
    @DeleteMapping("/users/{userId}/admin-access")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Void>> removeAdminAccess(@PathVariable Long userId, @AuthenticationPrincipal UserDetails adminDetails) {
        userService.removeAdminAccess(userId, adminDetails.getUsername());
        return ResponseEntity.ok(ApiResponse.success(null, "Admin access revoked successfully"));
    }
}
