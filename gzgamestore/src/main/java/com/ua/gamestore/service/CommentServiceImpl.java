package com.ua.gamestore.service;

import com.ua.gamestore.domain.Comment;
import com.ua.gamestore.exception.CommentNotFoundException;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.repository.CommentRepository;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.service.mapper.CommentMapper;
import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;
import com.ua.gamestore.web.dto.ReplyRequest;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CommentServiceImpl implements CommentService {

    private final GameRepository gameRepository;
    private final CommentRepository commentRepository;
    private final CommentMapper mapper;

    public CommentServiceImpl(GameRepository gameRepository, CommentRepository commentRepository,
                              CommentMapper mapper) {
        this.gameRepository = gameRepository;
        this.commentRepository = commentRepository;
        this.mapper = mapper;
    }

    @Override
    public List<CommentDto> findByGame(Long gameId) {
        requireGame(gameId);
        return commentRepository.findByGameIdOrderByCreatedAtDesc(gameId).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public CommentDto add(Long gameId, CommentRequest request) {
        requireGame(gameId);
        return mapper.toDto(commentRepository.save(mapper.toDomain(gameId, request)));
    }

    @Override
    public List<CommentDto> findByReplyAuthor(String author) {
        return commentRepository.findByRepliesAuthor(author).stream()
                .map(mapper::toDto)
                .toList();
    }

    @Override
    public CommentDto addReply(String commentId, ReplyRequest request) {
        Comment comment = requireComment(commentId);
        comment.getReplies().add(mapper.toReply(request));
        return mapper.toDto(commentRepository.save(comment));
    }

    @Override
    public CommentDto update(String commentId, CommentRequest request) {
        Comment comment = requireComment(commentId);
        comment.setAuthor(request.author());
        comment.setRating(request.rating());
        comment.setText(request.text());
        return mapper.toDto(commentRepository.save(comment));
    }

    @Override
    public void delete(String commentId) {
        commentRepository.delete(requireComment(commentId));
    }

    private Comment requireComment(String commentId) {
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new CommentNotFoundException(commentId));
    }

    private void requireGame(Long gameId) {
        gameRepository.findById(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
    }
}
