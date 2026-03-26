package org.example.revhire.service;
import org.example.revhire.dto.mindbuzz.*;
import org.example.revhire.model.User;
import java.util.List;
public interface MindBuzzService {
    List<TechnologyDTO> getAllTechnologies();
    List<QuizQuestionDTO> getQuizQuestionsByLevel(Long technologyId, Integer level);
    List<QuizQuestionDTO> getExamQuestions(Long technologyId);
    AssessmentResultDTO submitQuiz(User user, QuizSubmissionDTO submission);
    List<CodingProblemDTO> getCodingProblemsByLevel(Long technologyId, Integer level);
    Integer submitCoding(User user, CodingSubmissionDTO submission);
    AssessmentResultDTO submitCodingAssessment(User user, CodingAssessmentSubmissionDTO submission);
    ExamAttemptDTO startExam(User user, Long technologyId);
    AssessmentResultDTO submitExam(User user, Long examAttemptId, QuizSubmissionDTO submission);
    boolean isLevelUnlocked(User user, Long technologyId, Integer level);
    java.util.Map<Long, Integer> getUserLevelProgress(User user);
    UserRankingDTO getUserRanking(Long userId);
    List<QuizAttemptHistoryDTO> getQuizHistory(User user);
    List<ExamAttemptHistoryDTO> getExamHistory(User user);
    List<CodingAttemptHistoryDTO> getCodingHistory(User user);
    void initializeTechnologies();
}
