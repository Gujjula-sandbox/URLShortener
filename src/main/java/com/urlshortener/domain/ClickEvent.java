package com.urlshortener.domain;

import java.time.Instant;

public record ClickEvent(
        String shortCode,
        Instant clickedAt,
        String referrer,
        String userAgent
) {
}
