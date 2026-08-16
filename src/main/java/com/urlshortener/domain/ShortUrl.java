package com.urlshortener.domain;

import java.time.Instant;
import java.util.Objects;

public final class ShortUrl {

    private final String shortCode;
    private final String originalUrl;
    private final Instant createdAt;
    private final Instant expiresAt;
    private final UrlStatus status;

    public ShortUrl(String shortCode, String originalUrl, Instant createdAt, Instant expiresAt, UrlStatus status) {
        this.shortCode = requireNotBlank(shortCode, "shortCode");
        this.originalUrl = requireNotBlank(originalUrl, "originalUrl");
        this.createdAt = Objects.requireNonNull(createdAt, "createdAt must not be null");
        this.expiresAt = expiresAt;
        this.status = Objects.requireNonNull(status, "status must not be null");
    }

    public static ShortUrl active(String shortCode, String originalUrl, Instant createdAt, Instant expiresAt) {
        return new ShortUrl(shortCode, originalUrl, createdAt, expiresAt, UrlStatus.ACTIVE);
    }

    public String getShortCode() {
        return shortCode;
    }

    public String getOriginalUrl() {
        return originalUrl;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getExpiresAt() {
        return expiresAt;
    }

    public UrlStatus getStatus() {
        return status;
    }

    private static String requireNotBlank(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " must not be blank");
        }
        return value;
    }
}
