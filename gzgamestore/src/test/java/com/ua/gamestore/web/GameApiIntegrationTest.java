package com.ua.gamestore.web;

import com.ua.gamestore.TestcontainersConfig;
import com.ua.gamestore.domain.Game;
import com.ua.gamestore.repository.GameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(properties = "gamestore.opensearch.enabled=false")
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
class GameApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameJpaRepository jpa;

    @BeforeEach
    void prepareData() {
        jpa.deleteAll();
        for (int i = 1; i <= 25; i++) {
            String developer = (i % 2 == 0) ? "Even Studio" : "Odd Studio";
            jpa.save(new Game(null, String.format("Game %02d", i), developer,
                    new BigDecimal(100 + i * 10), 2020, "/covers/test.jpg",
                    "Тестова гра.", "Жанр", "PC"));
        }
    }

    @Test
    void page_returnsSecondPageWithMetadata() throws Exception {
        mockMvc.perform(get("/api/games/page?page=1&size=10&sort=title,asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(10))
                .andExpect(jsonPath("$.content[0].title").value("Game 11"))
                .andExpect(jsonPath("$.page").value(1))
                .andExpect(jsonPath("$.totalElements").value(25))
                .andExpect(jsonPath("$.totalPages").value(3));
    }

    @Test
    void page_filtersByDeveloper() throws Exception {
        mockMvc.perform(get("/api/games/page?developer=even&size=5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content.length()").value(5))
                .andExpect(jsonPath("$.totalElements").value(12));
    }

    @Test
    void search_findsByWord() throws Exception {
        mockMvc.perform(get("/api/games/search").param("q", "game"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(25));
        mockMvc.perform(get("/api/games/search").param("q", "zzzmissing"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(0));
    }

    @Test
    void count_usesStoredFunction() throws Exception {
        mockMvc.perform(get("/api/games/count").param("developer", "odd studio"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.count").value(13));
    }
}
