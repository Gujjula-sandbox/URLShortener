package com.urlshortener.repository;

import com.urlshortener.domain.ClickEvent;
import com.urlshortener.dto.UrlAnalytics;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryAnalyticsRepository implements AnalyticsRepository {

    private final ConcurrentMap<String, AnalyticsAccumulator> analytics = new ConcurrentHashMap<>();

    @Override
    public void record(ClickEvent event) {
        AnalyticsAccumulator accumulator = analytics.computeIfAbsent(event.shortCode(), key -> new AnalyticsAccumulator());
        accumulator.record(event.clickedAt());
    }

    @Override
    public UrlAnalytics getAnalytics(String shortCode) {
        AnalyticsAccumulator accumulator = analytics.get(shortCode);
        if (accumulator == null) {
            return new UrlAnalytics(shortCode, 0, Map.of(), null);
        }
        return accumulator.toAnalytics(shortCode);
    }

    private static final class AnalyticsAccumulator {

        private final LongAdder totalClicks = new LongAdder();
        private final AtomicReference<Instant> lastClickedAt = new AtomicReference<>();
        private final ConcurrentMap<LocalDate, LongAdder> clicksByDay = new ConcurrentHashMap<>();

        void record(Instant clickedAt) {
            totalClicks.increment();
            lastClickedAt.accumulateAndGet(clickedAt, (current, incoming) ->
                    current == null || incoming.isAfter(current) ? incoming : current
            );
            LocalDate day = clickedAt.atZone(ZoneOffset.UTC).toLocalDate();
            clicksByDay.computeIfAbsent(day, ignored -> new LongAdder()).increment();
        }

        UrlAnalytics toAnalytics(String shortCode) {
            Map<LocalDate, Long> dayCounts = clicksByDay.entrySet().stream()
                    .collect(Collectors.toUnmodifiableMap(Map.Entry::getKey, entry -> entry.getValue().sum()));
            return new UrlAnalytics(shortCode, totalClicks.sum(), dayCounts, lastClickedAt.get());
        }
    }
}
