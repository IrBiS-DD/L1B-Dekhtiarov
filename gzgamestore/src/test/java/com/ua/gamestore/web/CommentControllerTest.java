package com.ua.gamestore.web;

import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.service.CommentService;
import com.ua.gamestore.web.dto.CommentDto;
import com.ua.gamestore.web.dto.CommentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(CommentController.class)
class CommentControllerTest {

    private static final String VALID_BODY = """
            {"author":"Олег","rating":5,"text":"Чудова гра"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CommentService commentService;

    private CommentDto sample() {
        return new CommentDto("c1", 1L, "Олег", 5, "Чудова гра", Instant.now(), List.of());
    }

    @Test
    void list_returnsComments() throws Exception {
        when(commentService.findByGame(1L)).thenReturn(List.of(sample()));

        mockMvc.perform(get("/api/games/1/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].author").value("Олег"));
    }

    @Test
    void create_returns201() throws Exception {
        when(commentService.add(eq(1L), any(CommentRequest.class))).thenReturn(sample());

        mockMvc.perform(post("/api/games/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("c1"));
    }

    @Test
    void create_returns400ForInvalidRating() throws Exception {
        String body = """
                {"author":"Олег","rating":7,"text":"Чудова гра"}
                """;

        mockMvc.perform(post("/api/games/1/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void create_returns404WhenGameMissing() throws Exception {
        when(commentService.add(eq(999L), any(CommentRequest.class)))
                .thenThrow(new GameNotFoundException(999L));

        mockMvc.perform(post("/api/games/999/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
