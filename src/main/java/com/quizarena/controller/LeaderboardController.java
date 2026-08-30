package com.quizarena.controller;

import com.quizarena.model.QuizResult;
import com.quizarena.service.LeaderboardService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
public class LeaderboardController {

    private final LeaderboardService leaderboardService;

    public LeaderboardController(LeaderboardService leaderboardService) {
        this.leaderboardService = leaderboardService;
    }

    @GetMapping("/leaderboard")
    public List<QuizResult> getLeaderboard(
            @RequestParam(required = false, defaultValue = "all") String range,
            @RequestParam(required = false, defaultValue = "50") int limit) {
        return leaderboardService.getLeaderboard(range, limit);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "service", "Quiz Arena API");
    }
}
