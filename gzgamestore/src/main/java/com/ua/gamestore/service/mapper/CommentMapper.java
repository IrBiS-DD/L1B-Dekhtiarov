package com.ua.gamestore.service.mapper;

import com.ua.gamestore.domain.Comment;
import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Component
public class CommentMapper {

    public Comment toDomain(Long gameId, CommentRequest r) {
        Comment c = new Comment();
        c.setGameId(gameId);
        c.setAuthor(r.author());
        c.setRating(r.rating());
        c.setText(r.text());
        c.setCreatedAt(Instant.now());
        return c;
    }

    public CommentDto toDto(Comment c) {
        return new CommentDto(c.getId(), c.getGameId(), c.getAuthor(), c.getRating(),
                c.getText(), c.getCreatedAt());
    }
}
