package com.ua.gamestore.repository;

import com.ua.gamestore.TestcontainersConfig;
import com.ua.gamestore.domain.Game;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.annotation.Import;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(properties = "gamestore.opensearch.enabled=false")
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

    @Test
    void findAll_paged_returnsRequestedPageWithTotals() {
        for (int i = 1; i <= 25; i++) {
            repository.save(newGame("Game " + i, "Test Studio", "Жанр", "100.00"));
        }

        Page<Game> page = repository.findAll(PageRequest.of(0, 10));

        assertThat(page.getContent()).hasSize(10);
        assertThat(page.getTotalElements()).isEqualTo(25);
        assertThat(page.getTotalPages()).isEqualTo(3);
    }

    @Test
    void findAll_paged_sortsByPriceDescending() {
        repository.save(newGame("Cheap", "Test Studio", "Жанр", "10.00"));
        repository.save(newGame("Expensive", "Test Studio", "Жанр", "900.00"));
        repository.save(newGame("Middle", "Test Studio", "Жанр", "300.00"));

        Page<Game> page = repository.findAll(PageRequest.of(0, 2, Sort.by("price").descending()));

        assertThat(page.getContent()).extracting(Game::getTitle)
                .containsExactly("Expensive", "Middle");
    }

    @Test
    void findByDeveloper_filtersAndPages() {
        repository.save(newGame("A", "Valve", "Жанр", "100.00"));
        repository.save(newGame("B", "Valve Software", "Жанр", "100.00"));
        repository.save(newGame("C", "Other Studio", "Жанр", "100.00"));

        Page<Game> page = repository.findByDeveloper("valve", PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    void findCheap_readsFromView() {
        repository.save(newGame("Cheap Game", "Test Studio", "Жанр", "100.00"));
        repository.save(newGame("Expensive Game", "Test Studio", "Жанр", "900.00"));

        List<Game> cheap = repository.findCheap();

        assertThat(cheap).extracting(Game::getTitle).containsExactly("Cheap Game");
    }

    @Test
    void searchFullText_findsByWordAndRanksByRelevance() {
        repository.save(new Game(null, "Space Adventure", "Studio", new BigDecimal("10.00"), 2020,
                "/c.jpg", "A story about a spaceship and its crew", "Жанр", "PC"));
        repository.save(new Game(null, "Spaceship Simulator", "Studio", new BigDecimal("20.00"), 2021,
                "/c.jpg", "Spaceship spaceship spaceship", "Жанр", "PC"));
        repository.save(newGame("Farm Life", "Studio", "Жанр", "30.00"));

        List<Game> found = repository.searchFullText("spaceship");

        assertThat(found).extracting(Game::getTitle)
                .containsExactly("Spaceship Simulator", "Space Adventure");
        assertThat(repository.searchFullText("nonexistentword")).isEmpty();
    }

    @Test
    void countByDeveloper_callsStoredFunction() {
        repository.save(newGame("A", "Valve", "Жанр", "100.00"));
        repository.save(newGame("B", "Valve", "Жанр", "100.00"));
        repository.save(newGame("C", "Other Studio", "Жанр", "100.00"));

        assertThat(repository.countByDeveloper("valve")).isEqualTo(2);
        assertThat(repository.countByDeveloper("Nobody")).isZero();
    }
}
