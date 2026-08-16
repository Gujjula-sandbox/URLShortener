package com.urlshortener.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

import com.urlshortener.domain.ShortUrl;
import com.urlshortener.domain.UrlStatus;
import com.urlshortener.exception.UrlDisabledException;
import com.urlshortener.exception.UrlExpiredException;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.UrlRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class RedirectServiceTest {

    private static final Instant NOW = Instant.parse("2026-08-15T20:00:00Z");

    @Mock
    private UrlRepository urlRepository;

    private RedirectService redirectService;

    @BeforeEach
    void setUp() {
        redirectService = new RedirectService(urlRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void existingActiveUrlReturnsDestination() {
        ShortUrl shortUrl = ShortUrl.active("abc1234", "https://example.com/path", NOW, NOW.plusSeconds(60));
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));

        String destination = redirectService.getDestinationUrl("abc1234");

        assertThat(destination).isEqualTo("https://example.com/path");
    }

    @Test
    void missingShortCodeThrowsNotFound() {
        when(urlRepository.findByShortCode("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> redirectService.getDestinationUrl("missing"))
                .isInstanceOf(UrlNotFoundException.class);
    }

    @Test
    void disabledShortUrlThrowsDisabledException() {
        ShortUrl shortUrl = new ShortUrl("abc1234", "https://example.com/path", NOW, null, UrlStatus.DISABLED);
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));

        assertThatThrownBy(() -> redirectService.getDestinationUrl("abc1234"))
                .isInstanceOf(UrlDisabledException.class);
    }

    @Test
    void expiredStatusThrowsExpiredException() {
        ShortUrl shortUrl = new ShortUrl("abc1234", "https://example.com/path", NOW, null, UrlStatus.EXPIRED);
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));

        assertThatThrownBy(() -> redirectService.getDestinationUrl("abc1234"))
                .isInstanceOf(UrlExpiredException.class);
    }

    @Test
    void pastExpirationThrowsExpiredException() {
        ShortUrl shortUrl = ShortUrl.active("abc1234", "https://example.com/path", NOW.minusSeconds(120), NOW.minusSeconds(1));
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));

        assertThatThrownBy(() -> redirectService.getDestinationUrl("abc1234"))
                .isInstanceOf(UrlExpiredException.class);
    }

    @Test
    void expirationEqualToNowThrowsExpiredException() {
        ShortUrl shortUrl = ShortUrl.active("abc1234", "https://example.com/path", NOW.minusSeconds(120), NOW);
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));

        assertThatThrownBy(() -> redirectService.getDestinationUrl("abc1234"))
                .isInstanceOf(UrlExpiredException.class);
    }
}
