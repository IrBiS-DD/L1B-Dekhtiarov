package com.ua.gamestore.service;

import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;
import com.ua.gamestore.web.dto.ReplyRequest;

import java.util.List;

public interface CommentService {
    List<CommentDto> findByGame(Long gameId);

    List<CommentDto> findByReplyAuthor(String author);

    CommentDto add(Long gameId, CommentRequest request);

    CommentDto addReply(String commentId, ReplyRequest request);

    CommentDto update(String commentId, CommentRequest request);

    void delete(String commentId);
}
