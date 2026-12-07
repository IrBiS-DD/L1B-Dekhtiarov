package com.ua.gamestore.web;

import com.ua.gamestore.service.CommentService;
import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;
import com.ua.gamestore.web.dto.ReplyRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
public class CommentController {

    private final CommentService commentService;

    public CommentController(CommentService commentService) {
        this.commentService = commentService;
    }

    @GetMapping("/games/{gameId}/comments")
    public List<CommentDto> list(@PathVariable Long gameId) {
        return commentService.findByGame(gameId);
    }

    @PostMapping("/games/{gameId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto create(@PathVariable Long gameId, @Valid @RequestBody CommentRequest request) {
        return commentService.add(gameId, request);
    }

    @GetMapping("/comments")
    public List<CommentDto> findByReplyAuthor(@RequestParam String replyAuthor) {
        return commentService.findByReplyAuthor(replyAuthor);
    }

    @PostMapping("/comments/{commentId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentDto reply(@PathVariable String commentId, @Valid @RequestBody ReplyRequest request) {
        return commentService.addReply(commentId, request);
    }

    @PutMapping("/comments/{commentId}")
    public CommentDto update(@PathVariable String commentId, @Valid @RequestBody CommentRequest request) {
        return commentService.update(commentId, request);
    }

    @DeleteMapping("/comments/{commentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String commentId) {
        commentService.delete(commentId);
    }
}
