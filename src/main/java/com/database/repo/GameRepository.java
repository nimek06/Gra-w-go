package com.database.repo;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.database.entity.GameEntity;

public interface GameRepository extends JpaRepository<GameEntity, Long> {
	List<GameEntity> findAllByOrderByStartedAtDesc();
}
