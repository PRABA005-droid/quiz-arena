package com.quizarena.dto;

import jakarta.validation.constraints.NotNull;

public class AnswerSubmitRequest {

    @NotNull(message = "questionId is required")
    private Long questionId;

    // Can be null/blank when the timer runs out with no selection
    private String selectedAnswer;

    private int responseTime;

    public Long getQuestionId() { return questionId; }
    public void setQuestionId(Long questionId) { this.questionId = questionId; }

    public String getSelectedAnswer() { return selectedAnswer; }
    public void setSelectedAnswer(String selectedAnswer) { this.selectedAnswer = selectedAnswer; }

    public int getResponseTime() { return responseTime; }
    public void setResponseTime(int responseTime) { this.responseTime = responseTime; }
}
