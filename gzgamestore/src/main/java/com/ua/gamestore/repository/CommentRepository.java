package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Comment;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CommentRepository extends MongoRepository<Comment, String> {

    List<Comment> findByGameIdOrderByCreatedAtDesc(Long gameId);

    List<Comment> findByRepliesAuthor(String author);
}
