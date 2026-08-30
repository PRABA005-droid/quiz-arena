package com.quizarena.controller;

import com.quizarena.dto.PlayerCreateRequest;
import com.quizarena.model.Player;
import com.quizarena.model.QuizResult;
import com.quizarena.service.LeaderboardService;
import com.quizarena.service.PlayerService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/players")
public class PlayerController {

    private final PlayerService playerService;
    private final LeaderboardService leaderboardService;

    public PlayerController(PlayerService playerService, LeaderboardService leaderboardService) {
        this.playerService = playerService;
        this.leaderboardService = leaderboardService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Player createPlayer(@Valid @RequestBody PlayerCreateRequest request) {
        return playerService.createPlayer(request);
    }

    @GetMapping("/{id}")
    public Player getPlayer(@PathVariable Long id) {
        return playerService.getById(id);
    }

    @GetMapping("/{id}/history")
    public List<QuizResult> getHistory(@PathVariable Long id) {
        return leaderboardService.getPlayerHistory(id);
    }
}
