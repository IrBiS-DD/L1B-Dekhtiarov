package com.ua.gamestore.repository;

import com.ua.gamestore.TestcontainersConfig;
import com.ua.gamestore.domain.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@Import(TestcontainersConfig.class)
class GameRepositoryIntegrationTest {

    @Autowired
    private GameRepository repository;

    @Autowired
    private GameJpaRepository jpa;

    @BeforeEach
    void cleanDatabase() {
        jpa.deleteAll();
    }

    private Game newGame(String title, String developer, String genre, String price) {
        return new Game(null, title, developer, new BigDecimal(price), 2020,
                "/covers/test.jpg", "Тестова гра.", genre, "PC");
    }

    @Test
    void save_assignsIdAndFindsById() {
        Game saved = repository.save(newGame("Save Test", "Test Studio", "Жанр", "99.00"));

        assertThat(saved.getId()).isNotNull();
        assertThat(repository.findById(saved.getId()))
                .isPresent()
                .get()
                .extracting(Game::getTitle)
                .isEqualTo("Save Test");
    }

    @Test
    void findByGenre_ignoresCase() {
        repository.save(newGame("Genre Test", "Test Studio", "ТестЖанр", "99.00"));

        List<Game> found = repository.findByGenre("тестжанр");

        assertThat(found).hasSize(1);
        assertThat(found.get(0).getTitle()).isEqualTo("Genre Test");
    }

    @Test
    void deleteById_removesGameAndReportsMissing() {
        Game saved = repository.save(newGame("Delete Test", "Test Studio", "Жанр", "99.00"));

        assertThat(repository.deleteById(saved.getId())).isTrue();
        assertThat(repository.findById(saved.getId())).isEmpty();
        assertThat(repository.deleteById(saved.getId())).isFalse();
    }

}
