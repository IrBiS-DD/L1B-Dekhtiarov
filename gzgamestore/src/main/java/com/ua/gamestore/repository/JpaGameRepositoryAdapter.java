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
    public Optional<Game> findById(Long id) {
        return jpa.findById(id);
    }

    @Override
    public List<Game> findByGenre(String genre) {
        return jpa.findByGenreIgnoreCase(genre);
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
