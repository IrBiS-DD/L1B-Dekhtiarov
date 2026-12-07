package com.ua.gamestore.service;

import com.ua.gamestore.domain.Game;
import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.search.GameSearchIndex;
import com.ua.gamestore.service.mapper.GameMapper;
import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import com.ua.gamestore.web.dto.PageDto;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GameServiceImplTest {

    private final GameRepository repository = mock(GameRepository.class);
    private final GameMapper mapper = new GameMapper();
    private final GameSearchIndex searchIndex = mock(GameSearchIndex.class);
    private final GameService service = new GameServiceImpl(repository, mapper, searchIndex);

    @Test
    void searchExternal_keepsEngineOrder() {
        Game hades = new Game(2L, "Hades", "Supergiant Games", new BigDecimal("199.00"), 2020,
                "/covers/hades.jpg", "Roguelike.", "RPG", "PC");
        when(searchIndex.search("game")).thenReturn(List.of(2L, 1L));
        when(repository.findAllById(List.of(2L, 1L))).thenReturn(List.of(portal(), hades));

        List<GameCardDto> result = service.searchExternal("game");

        assertThat(result).extracting(GameCardDto::title).containsExactly("Hades", "Portal 2");
    }

    private Game portal() {
        return new Game(1L, "Portal 2", "Valve", new BigDecimal("175.00"), 2011,
                "/covers/portal2.jpg", "Головоломка з порталами.", "Головоломка", "PC");
    }

    @Test
    void findById_returnsGame() {
        when(repository.findById(1L)).thenReturn(Optional.of(portal()));

        GameDetailDto dto = service.findById(1L);

        assertThat(dto.id()).isEqualTo(1L);
        assertThat(dto.title()).isEqualTo("Portal 2");
    }

    @Test
    void findById_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(999L))
                .isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void findAll_withGenre_usesGenreFilter() {
        when(repository.findByGenre("Головоломка")).thenReturn(List.of(portal()));

        List<GameCardDto> result = service.findAll("Головоломка", null);

        assertThat(result).hasSize(1);
        verify(repository).findByGenre("Головоломка");
    }

    @Test
    void create_assignsIdFromRepository() {
        when(repository.save(any(Game.class))).thenAnswer(invocation -> {
            Game game = invocation.getArgument(0);
            game.setId(5L);
            return game;
        });
        GameRequest request = new GameRequest("Celeste", "Maddy Makes Games",
                new BigDecimal("199.00"), 2018, "Платформер", "/covers/celeste.jpg",
                "Платформер про підйом на гору.", "PC");

        GameDetailDto dto = service.create(request);

        assertThat(dto.id()).isEqualTo(5L);
        assertThat(dto.title()).isEqualTo("Celeste");
        verify(repository).save(any(Game.class));
        verify(searchIndex).index(any(Game.class));
    }

    @Test
    void findPage_mapsContentAndMetadata() {
        Pageable pageable = PageRequest.of(0, 2);
        when(repository.findAll(pageable)).thenReturn(new PageImpl<>(List.of(portal()), pageable, 1));

        PageDto<GameCardDto> result = service.findPage(null, pageable);

        assertThat(result.content()).hasSize(1);
        assertThat(result.content().get(0).title()).isEqualTo("Portal 2");
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isEqualTo(1);
    }

    @Test
    void findPage_withDeveloper_usesDeveloperFilter() {
        Pageable pageable = PageRequest.of(0, 5);
        when(repository.findByDeveloper("Valve", pageable))
                .thenReturn(new PageImpl<>(List.of(portal()), pageable, 1));

        PageDto<GameCardDto> result = service.findPage("Valve", pageable);

        assertThat(result.totalElements()).isEqualTo(1);
        verify(repository).findByDeveloper("Valve", pageable);
    }

    @Test
    void search_returnsEmptyForBlankQuery() {
        assertThat(service.search("  ")).isEmpty();
        verify(repository, org.mockito.Mockito.never()).searchFullText(any());
    }

    @Test
    void search_delegatesToRepository() {
        when(repository.searchFullText("portal")).thenReturn(List.of(portal()));

        List<GameCardDto> result = service.search("portal");

        assertThat(result).hasSize(1);
        assertThat(result.get(0).title()).isEqualTo("Portal 2");
    }

    @Test
    void countByDeveloper_delegatesToRepository() {
        when(repository.countByDeveloper("Valve")).thenReturn(2L);

        assertThat(service.countByDeveloper("Valve")).isEqualTo(2L);
    }

    @Test
    void update_throwsWhenNotFound() {
        when(repository.findById(999L)).thenReturn(Optional.empty());
        GameRequest request = new GameRequest("X", "Y", new BigDecimal("1"), 2000,
                "Z", "/x.jpg", "d", "PC");

        assertThatThrownBy(() -> service.update(999L, request))
                .isInstanceOf(GameNotFoundException.class);
    }

    @Test
    void delete_throwsWhenNotFound() {
        when(repository.deleteById(999L)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(999L))
                .isInstanceOf(GameNotFoundException.class);
    }
}
