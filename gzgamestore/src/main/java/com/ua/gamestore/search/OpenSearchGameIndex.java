package com.ua.gamestore.search;

import com.ua.gamestore.domain.Game;
import org.opensearch.client.opensearch.OpenSearchClient;
import org.opensearch.client.opensearch._types.Refresh;
import org.opensearch.client.opensearch.core.SearchResponse;
import org.opensearch.client.opensearch.core.search.Hit;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Objects;

@Component
@ConditionalOnProperty(name = "gamestore.opensearch.enabled", havingValue = "true", matchIfMissing = true)
public class OpenSearchGameIndex implements GameSearchIndex {

    private static final String INDEX = "games";

    private final OpenSearchClient client;

    public OpenSearchGameIndex(OpenSearchClient client) {
        this.client = client;
    }

    @Override
    public void createIndexIfMissing() {
        try {
            if (!client.indices().exists(e -> e.index(INDEX)).value()) {
                client.indices().create(c -> c.index(INDEX));
            }
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void index(Game game) {
        try {
            client.index(i -> i.index(INDEX)
                    .id(String.valueOf(game.getId()))
                    .document(GameDocument.from(game))
                    .refresh(Refresh.True));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public void delete(Long id) {
        try {
            client.delete(d -> d.index(INDEX).id(String.valueOf(id)).refresh(Refresh.True));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    @Override
    public List<Long> search(String query) {
        try {
            SearchResponse<GameDocument> response = client.search(s -> s
                            .index(INDEX)
                            .size(50)
                            .query(q -> q.multiMatch(m -> m.query(query).fields("title^2", "description"))),
                    GameDocument.class);
            return response.hits().hits().stream()
                    .map(Hit::source)
                    .filter(Objects::nonNull)
                    .map(GameDocument::id)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
