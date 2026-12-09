package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Testcontainers
class GameJpaRepositoryDataJpaTest {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> db = new PostgreSQLContainer<>("postgres:16-alpine");

    @Autowired
    private GameJpaRepository repository;

    @Autowired
    private TestEntityManager entityManager;

    @BeforeEach
    void cleanTable() {
        repository.deleteAll();
        entityManager.flush();
    }

    private Game persist(String title, String description, String developer, String price) {
        Game game = new Game(null, title, developer, new BigDecimal(price), 2020,
                "/covers/test.jpg", description, "Жанр", "PC");
        return entityManager.persistAndFlush(game);
    }

    @Test
    void search_findsByWord_notBySubstring() {
        persist("Space Cadet", "Short story", "Studio", "10.00");
        persist("Spaceship Adventure", "Long journey", "Studio", "20.00");

        assertThat(repository.searchFullText("space"))
                .extracting(Game::getTitle)
                .containsExactly("Space Cadet");
        assertThat(repository.searchFullText("spaceship"))
                .extracting(Game::getTitle)
                .containsExactly("Spaceship Adventure");
    }

    @Test
    void search_withSeveralWords_narrowsResult() {
        persist("Red Dragon", "Tale", "Studio", "10.00");
        persist("Red Castle", "Tale", "Studio", "10.00");
        persist("Blue Dragon", "Tale", "Studio", "10.00");

        assertThat(repository.searchFullText("red")).hasSize(2);
        assertThat(repository.searchFullText("red dragon"))
                .extracting(Game::getTitle)
                .containsExactly("Red Dragon");
    }

    @Test
    void search_ranksMoreRelevantFirst() {
        persist("Note", "A short note about a spaceship", "Studio", "10.00");
        persist("Spaceship spaceship spaceship", "Spaceship", "Studio", "20.00");

        assertThat(repository.searchFullText("spaceship"))
                .extracting(Game::getTitle)
                .containsExactly("Spaceship spaceship spaceship", "Note");
    }

    @Test
    void page_returnsRequestedSizeAndTotals() {
        for (int i = 1; i <= 25; i++) {
            persist("Game " + i, "Tale", "Studio", "100.00");
        }

        Page<Game> page = repository.findAll(PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void page_sortsByPriceDescending() {
        persist("Cheap", "Tale", "Studio", "10.00");
        persist("Expensive", "Tale", "Studio", "900.00");
        persist("Middle", "Tale", "Studio", "300.00");

        Page<Game> page = repository.findAll(PageRequest.of(0, 2, Sort.by("price").descending()));

        assertThat(page.getContent())
                .extracting(Game::getTitle)
                .containsExactly("Expensive", "Middle");
    }

    @Test
    void filter_byDeveloper_ignoresCaseAndPages() {
        persist("A", "Tale", "Valve", "10.00");
        persist("B", "Tale", "Valve Software", "10.00");
        persist("C", "Tale", "Other Studio", "10.00");

        Page<Game> page = repository.findByDeveloperContainingIgnoreCase("valve", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
    }
}
