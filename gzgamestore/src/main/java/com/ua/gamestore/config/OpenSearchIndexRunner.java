package com.ua.gamestore.config;

import com.ua.gamestore.repository.GameRepository;
import com.ua.gamestore.search.GameSearchIndex;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(name = "gamestore.opensearch.enabled", havingValue = "true", matchIfMissing = true)
public class OpenSearchIndexRunner implements ApplicationRunner {

    private final GameRepository repository;
    private final GameSearchIndex searchIndex;

    public OpenSearchIndexRunner(GameRepository repository, GameSearchIndex searchIndex) {
        this.repository = repository;
        this.searchIndex = searchIndex;
    }

    @Override
    public void run(ApplicationArguments args) {
        searchIndex.createIndexIfMissing();
        repository.findAll().forEach(searchIndex::index);
    }
}
