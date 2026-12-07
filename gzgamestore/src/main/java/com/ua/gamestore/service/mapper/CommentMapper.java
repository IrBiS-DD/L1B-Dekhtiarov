package com.ua.gamestore.service.mapper;

import com.ua.gamestore.domain.Comment;
import com.ua.gamestore.domain.Reply;
import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;
import com.ua.gamestore.web.dto.ReplyDto;
import com.ua.gamestore.web.dto.ReplyRequest;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;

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

    public Reply toReply(ReplyRequest r) {
        Reply reply = new Reply();
        reply.setAuthor(r.author());
        reply.setText(r.text());
        reply.setCreatedAt(Instant.now());
        return reply;
    }

    public CommentDto toDto(Comment c) {
        List<ReplyDto> replies = c.getReplies().stream()
                .map(r -> new ReplyDto(r.getAuthor(), r.getText(), r.getCreatedAt()))
                .toList();
        return new CommentDto(c.getId(), c.getGameId(), c.getAuthor(), c.getRating(),
                c.getText(), c.getCreatedAt(), replies);
    }
}
