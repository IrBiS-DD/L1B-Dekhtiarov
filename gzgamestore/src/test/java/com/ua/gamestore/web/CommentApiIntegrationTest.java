package com.ua.gamestore.web;

import com.ua.gamestore.TestcontainersConfig;
import com.ua.gamestore.domain.Game;
import com.ua.gamestore.repository.CommentRepository;
import com.ua.gamestore.repository.GameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class CommentApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameJpaRepository gameJpa;

    @Autowired
    private CommentRepository commentRepository;

    private Long gameId;

    @BeforeEach
    void prepareData() {
        commentRepository.deleteAll();
        gameJpa.deleteAll();
        Game game = gameJpa.save(new Game(null, "Comment Test Game", "Test Studio",
                new BigDecimal("100.00"), 2020, "/covers/test.jpg", "Тестова гра.", "Жанр", "PC"));
        gameId = game.getId();
    }

    private String body(String author, int rating, String text) {
        return String.format("{\"author\":\"%s\",\"rating\":%d,\"text\":\"%s\"}", author, rating, text);
    }

    @Test
    void addAndReadComments_newestFirst() throws Exception {
        mockMvc.perform(post("/api/games/" + gameId + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("First", 4, "Перший коментар")))
                .andExpect(status().isCreated());
        Thread.sleep(5);
        mockMvc.perform(post("/api/games/" + gameId + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("Second", 5, "Другий коментар")))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/games/" + gameId + "/comments"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].author").value("Second"))
                .andExpect(jsonPath("$[1].author").value("First"));
    }

    @Test
    void addComment_returns404ForMissingGame() throws Exception {
        mockMvc.perform(post("/api/games/999999/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("Ghost", 3, "Гри немає")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void addComment_returns400ForInvalidRating() throws Exception {
        mockMvc.perform(post("/api/games/" + gameId + "/comments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body("Bad", 9, "Рейтинг неправильний")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.details").isArray());
    }
}
