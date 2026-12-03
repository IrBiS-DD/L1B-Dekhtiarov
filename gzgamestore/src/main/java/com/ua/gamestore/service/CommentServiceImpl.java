package com.ua.gamestore.service;

import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.repository.CommentRepository;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.service.mapper.CommentMapper;
import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;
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

    private void requireGame(Long gameId) {
        gameRepository.findById(gameId).orElseThrow(() -> new GameNotFoundException(gameId));
    }
}
