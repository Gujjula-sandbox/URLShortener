package com.urlshortener.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import java.time.Instant;

@Schema(description = "Request body for creating a shortened URL.")
public record CreateShortUrlRequest(
        @Schema(example = "https://example.com/products/agentic-engineering")
        @NotBlank
        String url,
        @Schema(example = "2026-12-31T23:59:59Z", nullable = true)
        Instant expiresAt
) {
}
