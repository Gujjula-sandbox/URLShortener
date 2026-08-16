package com.urlshortener.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.urlshortener.domain.ShortUrl;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.Test;

class InMemoryUrlRepositoryTest {

    private final InMemoryUrlRepository repository = new InMemoryUrlRepository();

    @Test
    void saveNewUrlReturnsTrue() {
        ShortUrl shortUrl = shortUrl("abc1234", "https://example.com/one");

        assertThat(repository.saveIfAbsent(shortUrl)).isTrue();
    }

    @Test
    void duplicateShortCodeReturnsFalseAndKeepsOriginalValue() {
        ShortUrl first = shortUrl("abc1234", "https://example.com/one");
        ShortUrl second = shortUrl("abc1234", "https://example.com/two");

        assertThat(repository.saveIfAbsent(first)).isTrue();
        assertThat(repository.saveIfAbsent(second)).isFalse();

        assertThat(repository.findByShortCode("abc1234")).contains(first);
    }

    @Test
    void findExistingReturnsStoredDomainObject() {
        ShortUrl shortUrl = shortUrl("abc1234", "https://example.com/one");

        repository.saveIfAbsent(shortUrl);

        assertThat(repository.findByShortCode("abc1234")).contains(shortUrl);
    }

    @Test
    void findMissingReturnsEmptyOptional() {
        assertThat(repository.findByShortCode("missing")).isEmpty();
    }

    @Test
    void deleteRemovesExistingUrl() {
        ShortUrl shortUrl = shortUrl("abc1234", "https://example.com/one");
        repository.saveIfAbsent(shortUrl);

        assertThat(repository.findByShortCode("abc1234")).isPresent();

        repository.delete("abc1234");

        assertThat(repository.findByShortCode("abc1234")).isEmpty();
    }

    @Test
    void atomicSaveAllowsOnlyOneConcurrentInsertForSameShortCode() throws Exception {
        int attempts = 20;
        ExecutorService executorService = Executors.newFixedThreadPool(8);
        List<Callable<Boolean>> tasks = new ArrayList<>();

        for (int i = 0; i < attempts; i++) {
            int index = i;
            tasks.add(() -> repository.saveIfAbsent(shortUrl("abc1234", "https://example.com/" + index)));
        }

        try {
            List<Future<Boolean>> results = executorService.invokeAll(tasks);
            long successfulSaves = results.stream()
                    .filter(result -> {
                        try {
                            return result.get();
                        } catch (Exception ex) {
                            throw new AssertionError(ex);
                        }
                    })
                    .count();

            assertThat(successfulSaves).isEqualTo(1);
            assertThat(repository.findAll()).hasSize(1);
        } finally {
            executorService.shutdownNow();
        }
    }

    private ShortUrl shortUrl(String shortCode, String originalUrl) {
        return ShortUrl.active(shortCode, originalUrl, Instant.parse("2026-08-15T20:00:00Z"), null);
    }
}
