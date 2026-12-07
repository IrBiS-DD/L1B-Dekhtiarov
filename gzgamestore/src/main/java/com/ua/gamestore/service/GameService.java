package com.ua.gamestore.service;

import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import com.ua.gamestore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface GameService {
    List<GameCardDto> findAll(String genre, String platform);

    PageDto<GameCardDto> findPage(String developer, Pageable pageable);

    List<GameCardDto> findCheap();

    List<GameCardDto> search(String q);

    List<GameCardDto> searchExternal(String q);

    long countByDeveloper(String developer);

    GameDetailDto findById(Long id);

    GameDetailDto create(GameRequest request);

    GameDetailDto update(Long id, GameRequest request);

    void delete(Long id);
}
