package com.urlshortener.service;

import com.urlshortener.domain.ShortUrl;
import com.urlshortener.exception.InvalidExpirationException;
import com.urlshortener.exception.ShortCodeGenerationException;
import com.urlshortener.generator.ShortCodeGenerator;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.validation.UrlValidator;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class UrlShorteningService {

    private static final int MAX_GENERATION_ATTEMPTS = 5;

    private final UrlRepository urlRepository;
    private final ShortCodeGenerator shortCodeGenerator;
    private final UrlValidator urlValidator;
    private final Clock clock;

    public UrlShorteningService(
            UrlRepository urlRepository,
            ShortCodeGenerator shortCodeGenerator,
            UrlValidator urlValidator,
            Clock clock
    ) {
        this.urlRepository = urlRepository;
        this.shortCodeGenerator = shortCodeGenerator;
        this.urlValidator = urlValidator;
        this.clock = clock;
    }

    public ShortUrl createShortUrl(String originalUrl, Instant expiresAt) {
        urlValidator.validate(originalUrl);

        Instant createdAt = Instant.now(clock);
        validateExpiration(expiresAt, createdAt);

        for (int attempt = 0; attempt < MAX_GENERATION_ATTEMPTS; attempt++) {
            ShortUrl shortUrl = ShortUrl.active(shortCodeGenerator.generate(), originalUrl, createdAt, expiresAt);
            if (urlRepository.saveIfAbsent(shortUrl)) {
                return shortUrl;
            }
        }

        throw new ShortCodeGenerationException("Unable to generate a unique short URL.");
    }

    private void validateExpiration(Instant expiresAt, Instant createdAt) {
        if (expiresAt != null && !expiresAt.isAfter(createdAt)) {
            throw new InvalidExpirationException("Expiration must be in the future.");
        }
    }
}
