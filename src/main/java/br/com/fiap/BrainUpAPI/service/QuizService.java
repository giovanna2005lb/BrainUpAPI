package br.com.fiap.BrainUpAPI.service;

import br.com.fiap.BrainUpAPI.model.Player;
import br.com.fiap.BrainUpAPI.model.Quiz;
import br.com.fiap.BrainUpAPI.model.Question;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CopyOnWriteArrayList;

@Service
public class QuizService {

    private Quiz quiz = new Quiz();
    private Map<String, List<SseEmitter>> emitters = new HashMap<>();

    public Quiz createQuiz(List<Question> questions) {
        quiz.setQuestions(questions);
        quiz.setPlayers(new ArrayList<>());
        return quiz;
    }

    public Quiz getQuiz() {
        return quiz;
    }

    public Player joinQuiz(String playerName) {
        var player = new Player();
        player.setName(playerName);
        player.setActive(true);
        player.setScore(0);
        quiz.getPlayers().add(player);
        sendSseEvent("player.joined", player);
        return player;
    }

    private void sendSseEvent(String eventName, Player player) {
        var emittersList = emitters.get(eventName);
        if (emittersList == null) return;
        for (var emitter : emittersList) {
            try {
                emitter.send(SseEmitter.event()
                        .name(eventName)
                        .data(player));
            } catch (IOException e) {
                removeEmitter(eventName, emitter);
            }
        }
    }

    public SseEmitter getEmitter() {
        var emitter = new SseEmitter(0L);
        emitter.onError((e) -> removeEmitter("player.joined", emitter));
        emitter.onTimeout(() -> removeEmitter("player.joined", emitter));

        emitters.computeIfAbsent("player.joined", key -> new CopyOnWriteArrayList<>()).add(emitter);
        return emitter;
    }

    private void removeEmitter(String eventName, SseEmitter emitter) {
        var emittersList = emitters.get(eventName);
        if (emittersList != null) {
            emittersList.remove(emitter);
            if (emittersList.isEmpty()) {
                emitters.remove(eventName);
            }
        }
    }

    public void leaveQuiz(UUID playerId) {
        var player = quiz.getPlayers().stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found"));

        quiz.getPlayers().remove(player);
        sendSseEvent("player.left", player);
    }

    public void updatePlayerScore(UUID playerId, int score) {
        var player = quiz.getPlayers().stream()
                .filter(p -> p.getId().equals(playerId))
                .findFirst()
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Player not found"));

        player.setScore(score);
        sendSseEvent("player.scoreUpdated", player);
    }
}
