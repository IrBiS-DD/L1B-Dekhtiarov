package com.ua.gamestore.search;

import com.ua.gamestore.domain.Game;

public record GameDocument(Long id, String title, String developer, String description) {

    public static GameDocument from(Game game) {
        return new GameDocument(game.getId(), game.getTitle(), game.getDeveloper(), game.getDescription());
    }
}
