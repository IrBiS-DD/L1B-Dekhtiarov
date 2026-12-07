package com.ua.gamestore.web;

import com.ua.gamestore.service.GameService;
import com.ua.gamestore.web.dto.DeveloperCountDto;
import com.ua.gamestore.web.dto.GameCardDto;
import com.ua.gamestore.web.dto.GameDetailDto;
import com.ua.gamestore.web.dto.GameRequest;
import com.ua.gamestore.web.dto.PageDto;
import org.springframework.data.domain.Pageable;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/games")
public class GameController {

    private final GameService gameService;

    public GameController(GameService gameService) {
        this.gameService = gameService;
    }

    @GetMapping
    public List<GameCardDto> list(@RequestParam(required = false) String genre,
                                  @RequestParam(required = false) String platform) {
        return gameService.findAll(genre, platform);
    }

    @GetMapping("/page")
    public PageDto<GameCardDto> page(@RequestParam(required = false) String developer,
                                     Pageable pageable) {
        return gameService.findPage(developer, pageable);
    }

    @GetMapping("/search")
    public List<GameCardDto> search(@RequestParam String q,
                                    @RequestParam(defaultValue = "fts") String mode) {
        if ("opensearch".equalsIgnoreCase(mode)) {
            return gameService.searchExternal(q);
        }
        return gameService.search(q);
    }

    @GetMapping("/cheap")
    public List<GameCardDto> cheap() {
        return gameService.findCheap();
    }

    @GetMapping("/count")
    public DeveloperCountDto count(@RequestParam String developer) {
        return new DeveloperCountDto(developer, gameService.countByDeveloper(developer));
    }

    @GetMapping("/{id}")
    public GameDetailDto getOne(@PathVariable Long id) {
        return gameService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public GameDetailDto create(@Valid @RequestBody GameRequest request) {
        return gameService.create(request);
    }

    @PutMapping("/{id}")
    public GameDetailDto update(@PathVariable Long id, @Valid @RequestBody GameRequest request) {
        return gameService.update(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        gameService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
