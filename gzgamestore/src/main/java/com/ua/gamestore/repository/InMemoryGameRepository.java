package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import org.springframework.context.annotation.Profile;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Repository
@Profile("inmemory")
public class InMemoryGameRepository implements GameRepository {

    private final Map<Long, Game> storage = new ConcurrentHashMap<>();
    private final AtomicLong sequence = new AtomicLong(0);

    @Override
    public List<Game> findAll() {
        return new ArrayList<>(storage.values());
    }

    @Override
    public Page<Game> findAll(Pageable pageable) {
        List<Game> all = findAll();
        int from = (int) Math.min(pageable.getOffset(), all.size());
        int to = Math.min(from + pageable.getPageSize(), all.size());
        return new PageImpl<>(all.subList(from, to), pageable, all.size());
    }

    @Override
    public Page<Game> findByDeveloper(String developer, Pageable pageable) {
        List<Game> filtered = storage.values().stream()
                .filter(g -> g.getDeveloper() != null
                        && g.getDeveloper().toLowerCase().contains(developer.toLowerCase()))
                .toList();
        int from = (int) Math.min(pageable.getOffset(), filtered.size());
        int to = Math.min(from + pageable.getPageSize(), filtered.size());
        return new PageImpl<>(filtered.subList(from, to), pageable, filtered.size());
    }

    @Override
    public List<Game> findAllById(List<Long> ids) {
        return ids.stream()
                .filter(storage::containsKey)
                .map(storage::get)
                .toList();
    }

    @Override
    public List<Game> findCheap() {
        return storage.values().stream()
                .filter(g -> g.getPrice() != null && g.getPrice().compareTo(new BigDecimal("250")) < 0)
                .toList();
    }

    @Override
    public List<Game> searchFullText(String q) {
        String needle = q.toLowerCase();
        return storage.values().stream()
                .filter(g -> (g.getTitle() != null && g.getTitle().toLowerCase().contains(needle))
                        || (g.getDescription() != null && g.getDescription().toLowerCase().contains(needle)))
                .toList();
    }

    @Override
    public long countByDeveloper(String developer) {
        return storage.values().stream()
                .filter(g -> developer.equalsIgnoreCase(g.getDeveloper()))
                .count();
    }

    @Override
    public Optional<Game> findById(Long id) {
        return Optional.ofNullable(storage.get(id));
    }

    @Override
    public List<Game> findByGenre(String genre) {
        return storage.values().stream()
                .filter(g -> genre.equalsIgnoreCase(g.getGenre()))
                .toList();
    }

    @Override
    public Game save(Game game) {
        if (game.getId() == null) {
            game.setId(sequence.incrementAndGet());
        }
        storage.put(game.getId(), game);
        return game;
    }

    @Override
    public boolean deleteById(Long id) {
        return storage.remove(id) != null;
    }
}
