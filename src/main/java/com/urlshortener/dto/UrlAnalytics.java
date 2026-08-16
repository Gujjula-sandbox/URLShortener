package com.urlshortener.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

@Schema(description = "Aggregated analytics for a short URL.")
public record UrlAnalytics(
        @Schema(example = "aB92Xk1")
        String shortCode,
        @Schema(example = "12")
        long totalClicks,
        Map<LocalDate, Long> clicksByDay,
        @Schema(example = "2026-08-15T20:00:00Z", nullable = true)
        Instant lastClickedAt
) {
}
