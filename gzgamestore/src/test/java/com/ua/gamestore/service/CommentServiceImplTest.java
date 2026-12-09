package com.ua.gamestore.service;

import com.ua.gamestore.domain.Comment;
import com.ua.gamestore.domain.Game;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.repository.CommentRepository;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.service.mapper.CommentMapper;
import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class CommentServiceImplTest {

    private final GameRepository gameRepository = mock(GameRepository.class);
    private final CommentRepository commentRepository = mock(CommentRepository.class);
    private final CommentService service =
            new CommentServiceImpl(gameRepository, commentRepository, new CommentMapper());

    private final CommentRequest request = new CommentRequest("Олег", 5, "Чудова гра");

    @Test
    void add_savesCommentForExistingGame() {
        when(gameRepository.findById(1L)).thenReturn(Optional.of(new Game()));
        when(commentRepository.save(any(Comment.class))).thenAnswer(invocation -> {
            Comment comment = invocation.getArgument(0);
            comment.setId("abc");
            return comment;
        });

        CommentDto dto = service.add(1L, request);

        assertThat(dto.id()).isEqualTo("abc");
        assertThat(dto.gameId()).isEqualTo(1L);
        assertThat(dto.rating()).isEqualTo(5);
        assertThat(dto.createdAt()).isNotNull();
    }

    @Test
    void add_throwsWhenGameMissing() {
        when(gameRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.add(999L, request))
                .isInstanceOf(GameNotFoundException.class);
        verify(commentRepository, never()).save(any(Comment.class));
    }

    @Test
    void findByGame_returnsMappedComments() {
        Comment comment = new Comment();
        comment.setId("c1");
        comment.setGameId(1L);
        comment.setAuthor("Олег");
        comment.setRating(4);
        comment.setText("Непогано");
        comment.setCreatedAt(Instant.now());
        when(gameRepository.findById(1L)).thenReturn(Optional.of(new Game()));
        when(commentRepository.findByGameIdOrderByCreatedAtDesc(1L)).thenReturn(List.of(comment));

        List<CommentDto> result = service.findByGame(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).author()).isEqualTo("Олег");
    }

    @Test
    void findByGame_throwsWhenGameMissing() {
        when(gameRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findByGame(999L))
                .isInstanceOf(GameNotFoundException.class);
    }
}
