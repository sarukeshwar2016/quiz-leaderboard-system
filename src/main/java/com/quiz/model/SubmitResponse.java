package com.quiz.model;

/**
 * Response body from POST /quiz/submit
 */
public class SubmitResponse {
    private boolean isCorrect;
    private boolean isIdempotent;
    private int submittedTotal;
    private int expectedTotal;
    private String message;

    public boolean isCorrect() { return isCorrect; }
    public boolean isIdempotent() { return isIdempotent; }
    public int getSubmittedTotal() { return submittedTotal; }
    public int getExpectedTotal() { return expectedTotal; }
    public String getMessage() { return message; }

    @Override
    public String toString() {
        return String.format(
            "SubmitResponse{isCorrect=%b, isIdempotent=%b, submittedTotal=%d, expectedTotal=%d, message='%s'}",
            isCorrect, isIdempotent, submittedTotal, expectedTotal, message
        );
    }
}
