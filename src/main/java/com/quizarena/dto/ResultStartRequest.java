package com.quizarena.dto;

import jakarta.validation.constraints.NotNull;

public class ResultStartRequest {

    @NotNull(message = "playerId is required")
    private Long playerId;

    private int totalQuestions = 10;
    private String category;
    private String difficulty;

    public Long getPlayerId() { return playerId; }
    public void setPlayerId(Long playerId) { this.playerId = playerId; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDifficulty() { return difficulty; }
    public void setDifficulty(String difficulty) { this.difficulty = difficulty; }
}
