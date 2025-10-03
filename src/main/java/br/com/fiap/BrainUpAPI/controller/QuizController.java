package br.com.fiap.BrainUpAPI.controller;

import br.com.fiap.BrainUpAPI.model.Player;
import br.com.fiap.BrainUpAPI.service.QuizService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.UUID;

@RestController
@RequestMapping("/quiz")
public class QuizController {

    private final QuizService quizService;

    public QuizController(QuizService quizService) {
        this.quizService = quizService;
    }

    @PostMapping("/start")
    @ResponseStatus(HttpStatus.CREATED)
    public PlayerResponse startQuiz(@RequestBody PlayerRequest playerRequest) {
        Player player = quizService.joinQuiz(playerRequest.getPlayerName());

        SseEmitter emitter = quizService.getEmitter();

        return new PlayerResponse(player.getId());
    }

    @GetMapping("/stream/admin")
    public SseEmitter getAdminStream() {
        return quizService.getEmitter();
    }

    // Endpoint para o jogador sair do quiz
    @PostMapping("/exit")
    public void exitQuiz(@RequestBody ExitRequest exitRequest) {
        quizService.leaveQuiz(exitRequest.getPlayerId());
    }

    public static class PlayerRequest {
        private String playerName;

        public String getPlayerName() {
            return playerName;
        }

        public void setPlayerName(String playerName) {
            this.playerName = playerName;
        }
    }

    public static class ExitRequest {
        private UUID playerId;

        public UUID getPlayerId() {
            return playerId;
        }

        public void setPlayerId(UUID playerId) {
            this.playerId = playerId;
        }
    }

    public static class PlayerResponse {
        private UUID playerId;

        public PlayerResponse(UUID playerId) {
            this.playerId = playerId;
        }

        public UUID getPlayerId() {
            return playerId;
        }

        public void setPlayerId(UUID playerId) {
            this.playerId = playerId;
        }
    }
}
