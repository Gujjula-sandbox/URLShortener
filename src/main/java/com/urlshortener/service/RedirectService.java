package com.urlshortener.service;

import com.urlshortener.domain.ShortUrl;
import com.urlshortener.domain.UrlStatus;
import com.urlshortener.exception.UrlDisabledException;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class RedirectService {

    private final UrlRepository urlRepository;
    private final Clock clock;

    public RedirectService(UrlRepository urlRepository, Clock clock) {
        this.urlRepository = urlRepository;
        this.clock = clock;
    }

    public String getDestinationUrl(String shortCode) {
        ShortUrl shortUrl = urlRepository.findByShortCode(shortCode)
                .orElseThrow(() -> new UrlNotFoundException("The requested short URL does not exist."));

        if (shortUrl.getStatus() == UrlStatus.DISABLED) {
            throw new UrlDisabledException("The requested short URL is disabled.");
        }

        if (shortUrl.getStatus() == UrlStatus.EXPIRED) {
            throw new UrlExpiredException("The requested short URL has expired.");
        }

        Instant now = Instant.now(clock);
        if (shortUrl.getExpiresAt() != null && !shortUrl.getExpiresAt().isAfter(now)) {
            throw new UrlExpiredException("The requested short URL has expired.");
        }

        return shortUrl.getOriginalUrl();
    }
}
