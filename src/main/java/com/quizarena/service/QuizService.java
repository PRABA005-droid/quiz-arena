package com.quizarena.service;

import com.quizarena.dto.AnswerResultResponse;
import com.quizarena.dto.AnswerSubmitRequest;
import com.quizarena.dto.ResultFinishRequest;
import com.quizarena.dto.ResultStartRequest;
import com.quizarena.exception.BadRequestException;
import com.quizarena.exception.ResourceNotFoundException;
import com.quizarena.model.PlayerAnswer;
import com.quizarena.model.Question;
import com.quizarena.model.QuizResult;
import com.quizarena.repository.PlayerAnswerRepository;
import com.quizarena.repository.QuizResultRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QuizService {

    /** Base point value fallback if a question has none set. */
    private static final int DEFAULT_BASE_POINTS = 100;
    /** Maximum bonus points awarded for answering quickly (out of a 15s window). */
    private static final int MAX_SPEED_BONUS = 50;
    /** Points added per current streak level on a correct answer. */
    private static final int STREAK_BONUS_PER_LEVEL = 25;
    /** The timer window questions are designed around, in seconds. */
    private static final int QUESTION_TIME_LIMIT = 15;

    private final QuizResultRepository quizResultRepository;
    private final PlayerAnswerRepository playerAnswerRepository;
    private final QuestionService questionService;

    public QuizService(QuizResultRepository quizResultRepository,
                        PlayerAnswerRepository playerAnswerRepository,
                        QuestionService questionService) {
        this.quizResultRepository = quizResultRepository;
        this.playerAnswerRepository = playerAnswerRepository;
        this.questionService = questionService;
    }

    public QuizResult startResult(ResultStartRequest request) {
        if (request.getTotalQuestions() <= 0) {
            throw new BadRequestException("totalQuestions must be greater than zero");
        }
        QuizResult result = new QuizResult();
        result.setPlayerId(request.getPlayerId());
        result.setTotalQuestions(request.getTotalQuestions());
        result.setCategory(request.getCategory());
        result.setDifficulty(request.getDifficulty());
        Long id = quizResultRepository.insert(result);
        return quizResultRepository.findById(id);
    }

    public QuizResult getResult(Long resultId) {
        QuizResult result = quizResultRepository.findById(resultId);
        if (result == null) {
            throw new ResourceNotFoundException("Quiz result not found with id " + resultId);
        }
        return result;
    }

    public AnswerResultResponse submitAnswer(Long resultId, AnswerSubmitRequest request) {
        QuizResult result = getResult(resultId);
        Question question = questionService.getByIdInternal(request.getQuestionId());

        String selected = request.getSelectedAnswer();
        boolean isCorrect = selected != null && selected.equalsIgnoreCase(question.getCorrectAnswer());

        // Compute current streak BEFORE this answer, from stored history (source of truth is the DB).
        int currentStreak = computeCurrentStreak(resultId);

        int pointsEarned = 0;
        int newStreak = currentStreak;

        if (isCorrect) {
            int basePoints = question.getPoints() > 0 ? question.getPoints() : DEFAULT_BASE_POINTS;
            int speedBonus = computeSpeedBonus(request.getResponseTime());
            newStreak = currentStreak + 1;
            int streakBonus = STREAK_BONUS_PER_LEVEL * newStreak;
            pointsEarned = basePoints + speedBonus + streakBonus;
        } else {
            newStreak = 0;
        }

        PlayerAnswer answer = new PlayerAnswer();
        answer.setResultId(resultId);
        answer.setQuestionId(question.getId());
        answer.setSelectedAnswer(selected);
        answer.setCorrectAnswer(question.getCorrectAnswer());
        answer.setCorrect(isCorrect);
        answer.setPointsEarned(pointsEarned);
        answer.setResponseTime(request.getResponseTime());
        playerAnswerRepository.insert(answer);

        int newScore = result.getScore() + pointsEarned;
        int newCorrect = result.getCorrectAnswers() + (isCorrect ? 1 : 0);
        int newWrong = result.getWrongAnswers() + (isCorrect ? 0 : 1);
        int newBestStreak = Math.max(result.getBestStreak(), newStreak);

        quizResultRepository.updateProgress(resultId, newScore, newCorrect, newWrong, newBestStreak);

        return new AnswerResultResponse(isCorrect, question.getCorrectAnswer(), pointsEarned,
                newStreak, newScore, question.getExplanation());
    }

    public QuizResult finishResult(Long resultId, ResultFinishRequest request) {
        QuizResult result = getResult(resultId);
        int answered = playerAnswerRepository.countByResultId(resultId);
        int unanswered = Math.max(0, result.getTotalQuestions() - answered);
        quizResultRepository.finish(resultId, unanswered, request.getTimeTaken());
        return quizResultRepository.findById(resultId);
    }

    public List<PlayerAnswer> getAnswers(Long resultId) {
        getResult(resultId); // 404 if missing
        return playerAnswerRepository.findByResultId(resultId);
    }

    private int computeCurrentStreak(Long resultId) {
        List<PlayerAnswer> recent = playerAnswerRepository.findByResultIdOrderByIdDesc(resultId);
        int streak = 0;
        for (PlayerAnswer a : recent) {
            if (a.isCorrect()) {
                streak++;
            } else {
                break;
            }
        }
        return streak;
    }

    private int computeSpeedBonus(int responseTimeSeconds) {
        if (responseTimeSeconds < 0) return 0;
        int remaining = QUESTION_TIME_LIMIT - responseTimeSeconds;
        if (remaining <= 0) return 0;
        int bonus = (int) Math.round((remaining / (double) QUESTION_TIME_LIMIT) * MAX_SPEED_BONUS);
        return Math.min(bonus, MAX_SPEED_BONUS);
    }
}
