package com.quizarena.dto;

public class AnswerResultResponse {

    private boolean correct;
    private String correctAnswer;
    private int pointsEarned;
    private int streak;
    private int totalScore;
    private String explanation;

    public AnswerResultResponse() {
    }

    public AnswerResultResponse(boolean correct, String correctAnswer, int pointsEarned,
                                 int streak, int totalScore, String explanation) {
        this.correct = correct;
        this.correctAnswer = correctAnswer;
        this.pointsEarned = pointsEarned;
        this.streak = streak;
        this.totalScore = totalScore;
        this.explanation = explanation;
    }

    public boolean isCorrect() { return correct; }
    public void setCorrect(boolean correct) { this.correct = correct; }

    public String getCorrectAnswer() { return correctAnswer; }
    public void setCorrectAnswer(String correctAnswer) { this.correctAnswer = correctAnswer; }

    public int getPointsEarned() { return pointsEarned; }
    public void setPointsEarned(int pointsEarned) { this.pointsEarned = pointsEarned; }

    public int getStreak() { return streak; }
    public void setStreak(int streak) { this.streak = streak; }

    public int getTotalScore() { return totalScore; }
    public void setTotalScore(int totalScore) { this.totalScore = totalScore; }

    public String getExplanation() { return explanation; }
    public void setExplanation(String explanation) { this.explanation = explanation; }
}
