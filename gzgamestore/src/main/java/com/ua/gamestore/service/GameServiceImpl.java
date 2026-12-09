package com.ua.gamestore.service;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.repository.GameRepository;

import com.ua.gamestore.service.mapper.GameMapper;
import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import com.ua.gamestore.web.dto.PageDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class GameServiceImpl implements GameService {

    private final GameRepository repository;
    private final GameMapper mapper;

    public GameServiceImpl(GameRepository repository, GameMapper mapper) {
        this.repository = repository;
        this.mapper = mapper;
    }

    @Override
    public List<GameCardDto> findAll(String genre, String platform) {
        List<Game> games = (genre == null || genre.isBlank())
                ? repository.findAll()
                : repository.findByGenre(genre);
        return games.stream()
                .filter(g -> platform == null || platform.isBlank()
                        || platform.equalsIgnoreCase(g.getPlatform()))
                .map(mapper::toCard)
                .toList();
    }

    @Override
    public PageDto<GameCardDto> findPage(String developer, Pageable pageable) {
        Page<Game> page = (developer == null || developer.isBlank())
                ? repository.findAll(pageable)
                : repository.findByDeveloper(developer, pageable);
        List<GameCardDto> content = page.getContent().stream().map(mapper::toCard).toList();
        return new PageDto<>(content, page.getNumber(), page.getSize(),
                page.getTotalElements(), page.getTotalPages());
    }

    @Override
    public List<GameCardDto> search(String q) {
        if (q == null || q.isBlank()) {
            return List.of();
        }
        return repository.searchFullText(q).stream().map(mapper::toCard).toList();
    }

    @Override
    public List<GameCardDto> findCheap() {
        return repository.findCheap().stream().map(mapper::toCard).toList();
    }

    @Override
    public long countByDeveloper(String developer) {
        return repository.countByDeveloper(developer);
    }

    @Override
    public GameDetailDto findById(Long id) {
        Game game = repository.findById(id)
                .orElseThrow(() -> new GameNotFoundException(id));
        return mapper.toDetail(game);
    }

    @Override
    public GameDetailDto create(GameRequest request) {
        Game game = mapper.toDomain(request);
        game.setId(null);
        return mapper.toDetail(repository.save(game));
    }

    @Override
    public GameDetailDto update(Long id, GameRequest request) {
        repository.findById(id).orElseThrow(() -> new GameNotFoundException(id));
        Game game = mapper.toDomain(request);
        game.setId(id);
        return mapper.toDetail(repository.save(game));
    }

    @Override
    public void delete(Long id) {
        if (!repository.deleteById(id)) {
            throw new GameNotFoundException(id);
        }
    }
}
