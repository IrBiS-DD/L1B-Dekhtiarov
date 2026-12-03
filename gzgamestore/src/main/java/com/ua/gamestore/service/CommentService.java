package com.ua.gamestore.service;

import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;

import java.util.List;

public interface CommentService {
    List<CommentDto> findByGame(Long gameId);

    CommentDto add(Long gameId, CommentRequest request);
}
