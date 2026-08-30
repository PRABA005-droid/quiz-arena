package com.quizarena.service;

import com.quizarena.model.QuizResult;
import com.quizarena.repository.QuizResultRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class LeaderboardService {

    private final QuizResultRepository quizResultRepository;

    public LeaderboardService(QuizResultRepository quizResultRepository) {
        this.quizResultRepository = quizResultRepository;
    }

    public List<QuizResult> getLeaderboard(String range, int limit) {
        int safeLimit = (limit <= 0 || limit > 100) ? 50 : limit;
        return quizResultRepository.findLeaderboard(range, safeLimit);
    }

    public List<QuizResult> getPlayerHistory(Long playerId) {
        return quizResultRepository.findByPlayerId(playerId);
    }
}
