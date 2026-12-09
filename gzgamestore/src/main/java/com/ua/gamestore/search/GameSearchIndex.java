package com.ua.gamestore.search;

import com.ua.gamestore.domain.Game;

import java.util.List;

public interface GameSearchIndex {

    void createIndexIfMissing();

    void index(Game game);

    void delete(Long id);

    List<Long> search(String query);
}
