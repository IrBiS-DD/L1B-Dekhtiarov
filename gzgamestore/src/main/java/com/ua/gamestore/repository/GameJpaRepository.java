package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface GameJpaRepository extends JpaRepository<Game, Long> {

    List<Game> findByGenreIgnoreCase(String genre);
}
