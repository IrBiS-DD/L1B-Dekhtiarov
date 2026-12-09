package com.ua.gamestore.repository;

import com.ua.gamestore.domain.Game;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface GameJpaRepository extends JpaRepository<Game, Long> {

    List<Game> findByGenreIgnoreCase(String genre);

    Page<Game> findByDeveloperContainingIgnoreCase(String developer, Pageable pageable);

    @Query(value = "SELECT id, title, developer, price, cover_url AS \"coverUrl\" FROM cheap_games ORDER BY id",
            nativeQuery = true)
    List<CheapGameView> findCheapGames();

    @Query(value = """
            SELECT id, title, developer, price, release_year, cover_url, description, genre, platform
            FROM games
            WHERE search_vector @@ plainto_tsquery('simple', :q)
            ORDER BY ts_rank(search_vector, plainto_tsquery('simple', :q)) DESC, id
            """, nativeQuery = true)
    List<Game> searchFullText(@Param("q") String q);

    @Query(value = "SELECT count_games_by_developer(:developer)", nativeQuery = true)
    long callCountByDeveloper(@Param("developer") String developer);

    interface CheapGameView {
        Long getId();

        String getTitle();

        String getDeveloper();

        BigDecimal getPrice();

        String getCoverUrl();
    }
}
