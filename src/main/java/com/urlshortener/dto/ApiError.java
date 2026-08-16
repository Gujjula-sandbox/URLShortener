package com.urlshortener.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;

@Schema(description = "Standard API error response.")
public record ApiError(
        @Schema(example = "INVALID_URL")
        String code,
        @Schema(example = "Only valid HTTP and HTTPS URLs are supported.")
        String message,
        @Schema(example = "2026-08-15T20:00:00Z")
        Instant timestamp,
        @Schema(example = "/api/v1/urls")
        String path
) {
}
