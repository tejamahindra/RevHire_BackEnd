package org.example.revhire.dto.mindbuzz;
public class CodingSubmissionDTO {
    private Long problemId;
    private String submittedCode;
    private String selectedOption;
    public CodingSubmissionDTO() {
    }
    public Long getProblemId() {
        return problemId;
    }
    public void setProblemId(Long problemId) {
        this.problemId = problemId;
    }
    public String getSubmittedCode() {
        return submittedCode;
    }
    public void setSubmittedCode(String submittedCode) {
        this.submittedCode = submittedCode;
    }
    public String getSelectedOption() {
        return selectedOption;
    }
    public void setSelectedOption(String selectedOption) {
        this.selectedOption = selectedOption;
    }
}
