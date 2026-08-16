package com.urlshortener.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.urlshortener.domain.ClickEvent;
import com.urlshortener.dto.UrlAnalytics;
import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.junit.jupiter.api.Test;

class InMemoryAnalyticsRepositoryTest {

    private final InMemoryAnalyticsRepository repository = new InMemoryAnalyticsRepository();

    @Test
    void firstClickIncrementsCountToOne() {
        repository.record(event("abc1234", "2026-08-15T20:00:00Z", null, null));

        UrlAnalytics analytics = repository.getAnalytics("abc1234");

        assertThat(analytics.totalClicks()).isEqualTo(1);
        assertThat(analytics.clicksByDay()).containsEntry(LocalDate.parse("2026-08-15"), 1L);
    }

    @Test
    void multipleClicksAreAggregated() {
        for (int i = 0; i < 5; i++) {
            repository.record(event("abc1234", "2026-08-15T20:00:00Z", "https://ref.example", "JUnit"));
        }

        assertThat(repository.getAnalytics("abc1234").totalClicks()).isEqualTo(5);
    }

    @Test
    void clicksAreAggregatedByUtcDay() {
        repository.record(event("abc1234", "2026-08-14T20:00:00Z", null, null));
        repository.record(event("abc1234", "2026-08-14T21:00:00Z", null, null));
        repository.record(event("abc1234", "2026-08-15T20:00:00Z", null, null));
        repository.record(event("abc1234", "2026-08-15T21:00:00Z", null, null));
        repository.record(event("abc1234", "2026-08-15T22:00:00Z", null, null));

        UrlAnalytics analytics = repository.getAnalytics("abc1234");

        assertThat(analytics.clicksByDay())
                .containsEntry(LocalDate.parse("2026-08-14"), 2L)
                .containsEntry(LocalDate.parse("2026-08-15"), 3L);
    }

    @Test
    void missingReferrerAndUserAgentDoNotPreventRecording() {
        repository.record(event("abc1234", "2026-08-15T20:00:00Z", null, null));

        assertThat(repository.getAnalytics("abc1234").totalClicks()).isEqualTo(1);
    }

    @Test
    void concurrentRecordingDoesNotLoseIncrements() throws Exception {
        int threads = 10;
        int clicksPerThread = 100;
        ExecutorService executorService = Executors.newFixedThreadPool(threads);
        List<Callable<Void>> tasks = new ArrayList<>();

        for (int thread = 0; thread < threads; thread++) {
            tasks.add(() -> {
                for (int click = 0; click < clicksPerThread; click++) {
                    repository.record(event("abc1234", "2026-08-15T20:00:00Z", null, null));
                }
                return null;
            });
        }

        try {
            executorService.invokeAll(tasks);
            assertThat(repository.getAnalytics("abc1234").totalClicks()).isEqualTo(threads * clicksPerThread);
        } finally {
            executorService.shutdownNow();
        }
    }

    private ClickEvent event(String shortCode, String clickedAt, String referrer, String userAgent) {
        return new ClickEvent(shortCode, Instant.parse(clickedAt), referrer, userAgent);
    }
}
