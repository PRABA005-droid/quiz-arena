package com.quizarena.service;

import com.quizarena.dto.PlayerCreateRequest;
import com.quizarena.exception.ResourceNotFoundException;
import com.quizarena.model.Player;
import com.quizarena.repository.PlayerRepository;
import org.springframework.stereotype.Service;

@Service
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerService(PlayerRepository playerRepository) {
        this.playerRepository = playerRepository;
    }

    public Player createPlayer(PlayerCreateRequest request) {
        Player player = new Player();
        player.setName(request.getName().trim());
        player.setEmail(request.getEmail());
        return playerRepository.insert(player);
    }

    public Player getById(Long id) {
        Player p = playerRepository.findById(id);
        if (p == null) {
            throw new ResourceNotFoundException("Player not found with id " + id);
        }
        return p;
    }
}
