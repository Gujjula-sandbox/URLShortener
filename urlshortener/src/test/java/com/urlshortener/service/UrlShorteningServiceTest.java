package com.urlshortener.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.urlshortener.domain.ShortUrl;
import com.urlshortener.domain.UrlStatus;
import com.urlshortener.exception.InvalidExpirationException;
import com.urlshortener.exception.InvalidUrlException;
import com.urlshortener.exception.ShortCodeGenerationException;
import com.urlshortener.generator.ShortCodeGenerator;
import com.urlshortener.repository.UrlRepository;
import com.urlshortener.validation.UrlValidator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class UrlShorteningServiceTest {

    private static final Instant NOW = Instant.parse("2026-08-15T20:00:00Z");

    @Mock
    private UrlRepository urlRepository;

    @Mock
    private ShortCodeGenerator shortCodeGenerator;

    private UrlShorteningService service;

    @BeforeEach
    void setUp() {
        service = new UrlShorteningService(
                urlRepository,
                shortCodeGenerator,
                new UrlValidator(),
                Clock.fixed(NOW, ZoneOffset.UTC)
        );
    }

    @Test
    void successfulCreationCreatesActiveShortUrl() {
        when(shortCodeGenerator.generate()).thenReturn("abc1234");
        when(urlRepository.saveIfAbsent(any(ShortUrl.class))).thenReturn(true);

        ShortUrl result = service.createShortUrl("https://example.com", NOW.plusSeconds(60));

        assertThat(result.getShortCode()).isEqualTo("abc1234");
        assertThat(result.getOriginalUrl()).isEqualTo("https://example.com");
        assertThat(result.getStatus()).isEqualTo(UrlStatus.ACTIVE);
        assertThat(result.getCreatedAt()).isEqualTo(NOW);
        assertThat(result.getExpiresAt()).isEqualTo(NOW.plusSeconds(60));
    }

    @Test
    void invalidUrlThrowsAndDoesNotStore() {
        assertThatThrownBy(() -> service.createShortUrl("not-a-url", null))
                .isInstanceOf(InvalidUrlException.class);
        assertThatThrownBy(() -> service.createShortUrl("javascript:alert(1)", null))
                .isInstanceOf(InvalidUrlException.class);
        assertThatThrownBy(() -> service.createShortUrl("ftp://example.com", null))
                .isInstanceOf(InvalidUrlException.class);
        assertThatThrownBy(() -> service.createShortUrl("https:///missing-host", null))
                .isInstanceOf(InvalidUrlException.class);

        verify(urlRepository, never()).saveIfAbsent(any());
    }

    @Test
    void expirationInPastThrowsAndDoesNotStore() {
        assertThatThrownBy(() -> service.createShortUrl("https://example.com", NOW.minusSeconds(1)))
                .isInstanceOf(InvalidExpirationException.class);

        verify(urlRepository, never()).saveIfAbsent(any());
    }

    @Test
    void expirationEqualToNowThrowsAndDoesNotStore() {
        assertThatThrownBy(() -> service.createShortUrl("https://example.com", NOW))
                .isInstanceOf(InvalidExpirationException.class);

        verify(urlRepository, never()).saveIfAbsent(any());
    }

    @Test
    void noExpirationLeavesExpirationNull() {
        when(shortCodeGenerator.generate()).thenReturn("abc1234");
        when(urlRepository.saveIfAbsent(any(ShortUrl.class))).thenReturn(true);

        ShortUrl result = service.createShortUrl("https://example.com", null);

        assertThat(result.getExpiresAt()).isNull();
    }

    @Test
    void collisionThenSuccessUsesSecondGeneratedCode() {
        when(shortCodeGenerator.generate()).thenReturn("abc1234", "def5678");
        when(urlRepository.saveIfAbsent(any(ShortUrl.class))).thenReturn(false, true);

        ShortUrl result = service.createShortUrl("https://example.com", null);

        assertThat(result.getShortCode()).isEqualTo("def5678");
        verify(shortCodeGenerator, times(2)).generate();
    }

    @Test
    void shouldSucceedAfterTwoCollisions() {
        when(shortCodeGenerator.generate()).thenReturn("abc1234", "def5678", "ghi9012");
        when(urlRepository.saveIfAbsent(any(ShortUrl.class))).thenReturn(false, false, true);

        ShortUrl result = service.createShortUrl("https://example.com", null);

        assertThat(result.getShortCode()).isEqualTo("ghi9012");
        verify(shortCodeGenerator, times(3)).generate();
        verify(urlRepository, times(3)).saveIfAbsent(any(ShortUrl.class));
    }

    @Test
    void maximumRetriesExceededThrowsAfterFiveAttempts() {
        when(shortCodeGenerator.generate()).thenReturn("abc1234", "def5678", "ghi9012", "jkl3456", "mno7890");
        when(urlRepository.saveIfAbsent(any(ShortUrl.class))).thenReturn(false);

        assertThatThrownBy(() -> service.createShortUrl("https://example.com", null))
                .isInstanceOf(ShortCodeGenerationException.class);

        verify(shortCodeGenerator, times(5)).generate();
        verify(urlRepository, times(5)).saveIfAbsent(any(ShortUrl.class));
    }
}
