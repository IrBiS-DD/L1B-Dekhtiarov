package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;
import java.util.Optional;

public interface GameRepository {
    List<Game> findAll();

    Page<Game> findAll(Pageable pageable);

    Page<Game> findByDeveloper(String developer, Pageable pageable);

    Optional<Game> findById(Long id);

    List<Game> findByGenre(String genre);

    List<Game> findAllById(List<Long> ids);

    List<Game> findCheap();

    List<Game> searchFullText(String q);

    long countByDeveloper(String developer);

    Game save(Game game);

    boolean deleteById(Long id);
}
