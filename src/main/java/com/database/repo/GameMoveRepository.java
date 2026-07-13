package com.database.repo;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.database.entity.GameMoveEntity;

public interface GameMoveRepository extends JpaRepository<GameMoveEntity, Long> {
    Optional<GameMoveEntity> findByGameIdAndTurn(Long gameId, int turn);

    Optional<GameMoveEntity> findTopByGameIdOrderByTurnDesc(Long gameId);
}
