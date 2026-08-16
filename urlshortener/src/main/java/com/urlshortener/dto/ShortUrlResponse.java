package com.urlshortener.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Created short URL response.")
public record ShortUrlResponse(
        @Schema(example = "aB92Xk1")
        String shortCode,
        @Schema(example = "http://localhost:8080/aB92Xk1")
        String shortUrl,
        @Schema(example = "https://example.com/products/agentic-engineering")
        String originalUrl,
        @Schema(example = "2026-08-15T20:00:00Z")
        Instant createdAt,
        @Schema(example = "2026-12-31T23:59:59Z", nullable = true)
        Instant expiresAt
) {
}
