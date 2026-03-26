package org.example.revhire.controller;
import org.example.revhire.dto.mindbuzz.*;
import org.example.revhire.dto.response.ApiResponse; 
import org.example.revhire.model.User;
import org.example.revhire.service.MindBuzzService;
import org.example.revhire.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import java.util.List;
@RestController
@RequestMapping("/api/mindbuzz")
@CrossOrigin(origins = "*")
public class MindBuzzController {
    private final MindBuzzService mindBuzzService;
    private final UserService userService;
    public MindBuzzController(MindBuzzService mindBuzzService, UserService userService) {
        this.mindBuzzService = mindBuzzService;
        this.userService = userService;
    }
    @GetMapping("/technologies")
    public ResponseEntity<ApiResponse<List<TechnologyDTO>>> getTechnologies() {
        List<TechnologyDTO> techs = mindBuzzService.getAllTechnologies();
        return ResponseEntity.ok(new ApiResponse<>(true, "Technologies fetched", techs));
    }
    @GetMapping("/quizzes/{techId}")
    public ResponseEntity<ApiResponse<List<QuizQuestionDTO>>> getQuizQuestions(
            @PathVariable Long techId,
            @RequestParam(defaultValue = "1") Integer level) {
        List<QuizQuestionDTO> questions = mindBuzzService.getQuizQuestionsByLevel(techId, level);
        return ResponseEntity.ok(new ApiResponse<>(true, "Quiz questions fetched for level " + level, questions));
    }
    @GetMapping("/exams/{techId}")
    public ResponseEntity<ApiResponse<List<QuizQuestionDTO>>> getExamQuestions(@PathVariable Long techId) {
        List<QuizQuestionDTO> questions = mindBuzzService.getExamQuestions(techId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Exam questions fetched", questions));
    }
    @PostMapping("/quiz/submit")
    public ResponseEntity<ApiResponse<AssessmentResultDTO>> submitQuiz(@RequestBody QuizSubmissionDTO submission) {
        try {
            User user = getCurrentUser();
            AssessmentResultDTO result = mindBuzzService.submitQuiz(user, submission);
            return ResponseEntity.ok(new ApiResponse<>(true, "Quiz submitted successfully", result));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>(false, "Quiz submission failed: " + e.getMessage()));
        }
    }
    @GetMapping("/coding/problems/{techId}")
    public ResponseEntity<ApiResponse<List<CodingProblemDTO>>> getCodingProblems(
            @PathVariable Long techId,
            @RequestParam(defaultValue = "1") Integer level) {
        List<CodingProblemDTO> problems = mindBuzzService.getCodingProblemsByLevel(techId, level);
        return ResponseEntity.ok(new ApiResponse<>(true, "Coding problems fetched for level " + level, problems));
    }
    @PostMapping("/coding/submit")
    public ResponseEntity<ApiResponse<Integer>> submitCoding(@RequestBody CodingSubmissionDTO submission) {
        User user = getCurrentUser();
        Integer score = mindBuzzService.submitCoding(user, submission);
        return ResponseEntity.ok(new ApiResponse<>(true, "Coding challenge submitted", score));
    }
    @PostMapping("/coding/submit-assessment")
    public ResponseEntity<ApiResponse<AssessmentResultDTO>> submitCodingAssessment(
            @RequestBody CodingAssessmentSubmissionDTO submission) {
        try {
            User user = getCurrentUser();
            AssessmentResultDTO result = mindBuzzService.submitCodingAssessment(user, submission);
            return ResponseEntity.ok(new ApiResponse<>(true, "Coding assessment submitted", result));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>(false, "Coding submission failed: " + e.getMessage()));
        }
    }
    @PostMapping("/exam/start/{techId}")
    public ResponseEntity<ApiResponse<ExamAttemptDTO>> startExam(@PathVariable Long techId) {
        User user = getCurrentUser();
        ExamAttemptDTO attempt = mindBuzzService.startExam(user, techId);
        return ResponseEntity.ok(new ApiResponse<>(true, "Exam started", attempt));
    }
    @PostMapping("/exam/submit/{attemptId}")
    public ResponseEntity<ApiResponse<AssessmentResultDTO>> submitExam(@PathVariable Long attemptId,
            @RequestBody QuizSubmissionDTO submission) {
        try {
            User user = getCurrentUser();
            AssessmentResultDTO result = mindBuzzService.submitExam(user, attemptId, submission);
            return ResponseEntity.ok(new ApiResponse<>(true, "Exam submitted", result));
        } catch (Exception e) {
            return ResponseEntity.internalServerError()
                    .body(new ApiResponse<>(false, "Exam submission failed: " + e.getMessage()));
        }
    }
    @GetMapping("/quiz/history")
    public ResponseEntity<ApiResponse<List<QuizAttemptHistoryDTO>>> getQuizHistory() {
        User user = getCurrentUser();
        List<QuizAttemptHistoryDTO> history = mindBuzzService.getQuizHistory(user);
        return ResponseEntity.ok(new ApiResponse<>(true, "Quiz history fetched", history));
    }
    @GetMapping("/exam/history")
    public ResponseEntity<ApiResponse<List<ExamAttemptHistoryDTO>>> getExamHistory() {
        User user = getCurrentUser();
        List<ExamAttemptHistoryDTO> history = mindBuzzService.getExamHistory(user);
        return ResponseEntity.ok(new ApiResponse<>(true, "Exam history fetched", history));
    }
    @GetMapping("/coding/history")
    public ResponseEntity<ApiResponse<List<CodingAttemptHistoryDTO>>> getCodingHistory() {
        User user = getCurrentUser();
        List<CodingAttemptHistoryDTO> history = mindBuzzService.getCodingHistory(user);
        return ResponseEntity.ok(new ApiResponse<>(true, "Coding history fetched", history));
    }
    @GetMapping("/my-rank")
    public ResponseEntity<ApiResponse<UserRankingDTO>> getMyRanking() {
        User user = getCurrentUser();
        UserRankingDTO ranking = mindBuzzService.getUserRanking(user.getId());
        return ResponseEntity.ok(new ApiResponse<>(true, "My ranking fetched", ranking));
    }
    @GetMapping("/level-progress")
    public ResponseEntity<ApiResponse<java.util.Map<Long, Integer>>> getLevelProgress() {
        User user = getCurrentUser();
        java.util.Map<Long, Integer> progress = mindBuzzService.getUserLevelProgress(user);
        return ResponseEntity.ok(new ApiResponse<>(true, "Level progress fetched", progress));
    }
    private User getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String email = auth.getName();
        return userService.getUserById(userService.getCurrentUserProfile(email).getId());
    }
}
