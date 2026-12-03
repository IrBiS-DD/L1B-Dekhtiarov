package com.ua.gamestore.web;

import com.ua.gamestore.exception.GameNotFoundException;
import com.ua.gamestore.service.GameService;
import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import com.ua.gamestore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(GameController.class)
class GameControllerTest {

    private static final String VALID_BODY = """
            {"title":"Celeste","developer":"Maddy Makes Games","price":199.00,"year":2018,
             "genre":"Платформер","coverUrl":"/covers/celeste.jpg",
             "description":"Платформер про підйом на гору.","platform":"PC"}
            """;

    private static final String INVALID_BODY = """
            {"title":"","developer":"Valve","price":-5,"year":2011,
             "genre":"Головоломка","coverUrl":"/x.jpg","description":"d","platform":"PC"}
            """;

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private GameService gameService;

    private GameDetailDto celeste() {
        return new GameDetailDto(5L, "Celeste", "Maddy Makes Games", new BigDecimal("199.00"),
                2018, "/covers/celeste.jpg", "Платформер про підйом на гору.", "Платформер", "PC");
    }

    @Test
    void list_returnsGames() throws Exception {
        when(gameService.findAll(null, null)).thenReturn(List.of(
                new GameCardDto(1L, "Portal 2", "Valve", new BigDecimal("175"), "/covers/portal2.jpg")));

        mockMvc.perform(get("/api/games"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Portal 2"));
    }

    @Test
    void page_returnsPageWithMetadata() throws Exception {
        when(gameService.findPage(any(), any(Pageable.class))).thenReturn(new PageDto<>(
                List.of(new GameCardDto(1L, "Portal 2", "Valve", new BigDecimal("175"), "/covers/portal2.jpg")),
                0, 2, 1L, 1));

        mockMvc.perform(get("/api/games/page?size=2&sort=price,desc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].title").value("Portal 2"))
                .andExpect(jsonPath("$.size").value(2))
                .andExpect(jsonPath("$.totalElements").value(1));
    }

    @Test
    void search_returnsMatchingGames() throws Exception {
        when(gameService.search("portal")).thenReturn(List.of(
                new GameCardDto(1L, "Portal 2", "Valve", new BigDecimal("175"), "/covers/portal2.jpg")));

        mockMvc.perform(get("/api/games/search").param("q", "portal"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Portal 2"));
    }

    @Test
    void cheap_returnsCards() throws Exception {
        when(gameService.findCheap()).thenReturn(List.of(
                new GameCardDto(2L, "Hades", "Supergiant Games", new BigDecimal("199"), "/covers/hades.jpg")));

        mockMvc.perform(get("/api/games/cheap"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Hades"));
    }

    @Test
    void count_returnsDeveloperCount() throws Exception {
        when(gameService.countByDeveloper("Valve")).thenReturn(2L);

        mockMvc.perform(get("/api/games/count?developer=Valve"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.developer").value("Valve"))
                .andExpect(jsonPath("$.count").value(2));
    }

    @Test
    void getOne_returnsGame() throws Exception {
        when(gameService.findById(5L)).thenReturn(celeste());

        mockMvc.perform(get("/api/games/5"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Celeste"))
                .andExpect(jsonPath("$.platform").value("PC"));
    }

    @Test
    void getOne_returns404WithErrorBody() throws Exception {
        when(gameService.findById(999L)).thenThrow(new GameNotFoundException(999L));

        mockMvc.perform(get("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Гру з id=999 не знайдено"));
    }

    @Test
    void create_returns201() throws Exception {
        when(gameService.create(any(GameRequest.class))).thenReturn(celeste());

        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5));
    }

    @Test
    void create_returns400ForInvalidBody() throws Exception {
        mockMvc.perform(post("/api/games")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(INVALID_BODY))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.details").isArray());
    }

    @Test
    void update_returns200() throws Exception {
        when(gameService.update(eq(5L), any(GameRequest.class))).thenReturn(celeste());

        mockMvc.perform(put("/api/games/5")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Celeste"));
    }

    @Test
    void update_returns404WhenMissing() throws Exception {
        when(gameService.update(eq(999L), any(GameRequest.class)))
                .thenThrow(new GameNotFoundException(999L));

        mockMvc.perform(put("/api/games/999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(VALID_BODY))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void delete_returns204() throws Exception {
        mockMvc.perform(delete("/api/games/5"))
                .andExpect(status().isNoContent());
    }

    @Test
    void delete_returns404WhenMissing() throws Exception {
        doThrow(new GameNotFoundException(999L)).when(gameService).delete(999L);

        mockMvc.perform(delete("/api/games/999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
