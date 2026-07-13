package com.database.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.database.entity.GameEntity;
import com.database.entity.GameMoveEntity;
import com.database.repo.GameMoveRepository;
import com.database.repo.GameRepository;

@Service
public class GameHistoryService {
    private final GameRepository gameRepository;
    private final GameMoveRepository gameMoveRepository;

    public GameHistoryService(GameRepository gameRepository, GameMoveRepository gameMoveRepository) {
        this.gameRepository = gameRepository;
        this.gameMoveRepository = gameMoveRepository;
    }

    public record GameInfo(long id, int boardSize, Instant startedAt, int lastTurn) {
    }

    @Transactional
    public long startNewGame(int boardSize, String initialBoardState) {
        GameEntity game = new GameEntity();
        game.setBoardSize(boardSize);
        game = gameRepository.save(game);

        saveState(game.getId(), 0, initialBoardState);
        return game.getId();
    }

    @Transactional
    public void saveState(long gameId, int turn, String boardState) {
        GameEntity game = gameRepository.getReferenceById(gameId);
        GameMoveEntity move = new GameMoveEntity();
        move.setGame(game);
        move.setTurn(turn);
        move.setBoardState(boardState);
        gameMoveRepository.save(move);
    }

    @Transactional
    public void recordMove(long gameId, int turn, char color, int x, int y, String boardState) {
        saveState(gameId, turn, boardState);
    }

    @Transactional
    public void recordPass(long gameId, int turn, char color, String boardState) {
        saveState(gameId, turn, boardState);
    }

    @Transactional(readOnly = true)
    public List<GameInfo> listGames() {
        List<GameEntity> games = gameRepository.findAllByOrderByStartedAtDesc();
        List<GameInfo> result = new ArrayList<>(games.size());
        for (GameEntity game : games) {
            int lastTurn = getLastTurn(game.getId()).orElse(0);
            result.add(new GameInfo(game.getId(), game.getBoardSize(), game.getStartedAt(), lastTurn));
        }
        return result;
    }

    @Transactional(readOnly = true)
    public GameInfo getGameInfo(long gameId) {
        GameEntity game = gameRepository.findById(gameId).orElse(null);
        if (game == null) {
            return null;
        }
        int lastTurn = getLastTurn(gameId).orElse(0);
        return new GameInfo(game.getId(), game.getBoardSize(), game.getStartedAt(), lastTurn);
    }

    @Transactional(readOnly = true)
    public int getLastTurnOrZero(long gameId) {
        return getLastTurn(gameId).orElse(0);
    }

    private Optional<Integer> getLastTurn(long gameId) {
        return gameMoveRepository.findTopByGameIdOrderByTurnDesc(gameId).map(GameMoveEntity::getTurn);
    }

    @Transactional(readOnly = true)
    public String getBoardState(long gameId, int turn) {
        return gameMoveRepository.findByGameIdAndTurn(gameId, turn)
                .map(GameMoveEntity::getBoardState)
                .orElse(null);
    }
}
