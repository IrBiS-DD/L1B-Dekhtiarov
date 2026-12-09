package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import org.springframework.context.annotation.Primary;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
@Primary
public class JpaGameRepositoryAdapter implements GameRepository {

    private final GameJpaRepository jpa;

    public JpaGameRepositoryAdapter(GameJpaRepository jpa) {
        this.jpa = jpa;
    }

    @Override
    public List<Game> findAll() {
        return jpa.findAll();
    }

    @Override
    public Page<Game> findAll(Pageable pageable) {
        return jpa.findAll(pageable);
    }

    @Override
    public Page<Game> findByDeveloper(String developer, Pageable pageable) {
        return jpa.findByDeveloperContainingIgnoreCase(developer, pageable);
    }

    @Override
    public Optional<Game> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public List<Game> findByGenre(String genre) {
        return jpa.findByGenreIgnoreCase(genre);
    }

    @Override
    public List<Game> findAllById(List<Long> ids) {
        return jpa.findAllById(ids);
    }

    @Override
    public List<Game> findCheap() {
        return jpa.findCheapGames().stream().map(view -> {
            Game game = new Game();
            game.setId(view.getId());
            game.setTitle(view.getTitle());
            game.setDeveloper(view.getDeveloper());
            game.setPrice(view.getPrice());
            game.setCoverUrl(view.getCoverUrl());
            return game;
        }).toList();
    }

    @Override
    public List<Game> searchFullText(String q) {
        return jpa.searchFullText(q);
    }

    @Override
    public long countByDeveloper(String developer) {
        return jpa.callCountByDeveloper(developer);
    }

    @Override
    public Game save(Game game) {
        return jpa.save(game);
    }

    @Override
    public boolean deleteById(Long id) {
        if (!jpa.existsById(id)) {
            return false;
        }
        jpa.deleteById(id);
        return true;
    }
}
