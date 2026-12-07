package com.ua.gamestore.web;

import com.ua.gamestore.TestcontainersConfig;
import com.ua.gamestore.repository.GameJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.wait.strategy.Wait;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfig.class)
@Testcontainers
class OpenSearchIntegrationTest {

    @Container
    static GenericContainer<?> openSearch = new GenericContainer<>("opensearchproject/opensearch:2.17.1")
            .withEnv("discovery.type", "single-node")
            .withEnv("DISABLE_SECURITY_PLUGIN", "true")
            .withEnv("OPENSEARCH_JAVA_OPTS", "-Xms512m -Xmx512m")
            .withExposedPorts(9200)
            .waitingFor(Wait.forHttp("/_cluster/health")
                    .forPort(9200)
                    .withStartupTimeout(Duration.ofMinutes(3)));

    @DynamicPropertySource
    static void openSearchProperties(DynamicPropertyRegistry registry) {
        registry.add("gamestore.opensearch.host", openSearch::getHost);
        registry.add("gamestore.opensearch.port", () -> openSearch.getMappedPort(9200));
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private GameJpaRepository gameJpa;

    @BeforeEach
    void cleanDatabase() {
        gameJpa.deleteAll();
    }

    @Test
    void createdGame_isFoundByWordFromTitleAndDescription() throws Exception {
        String body = """
                {"title":"Zephyrquest","developer":"Test Studio","price":100.00,"year":2020,
                 "genre":"RPG","coverUrl":"/x.jpg","description":"Story about a quixotic knight","platform":"PC"}
                """;
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(body))
                .andExpect(status().isCreated());

        mockMvc.perform(get("/api/games/search").param("q", "zephyrquest").param("mode", "opensearch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Zephyrquest"));

        mockMvc.perform(get("/api/games/search").param("q", "quixotic").param("mode", "opensearch"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Zephyrquest"));
    }
}
