package com.urlshortener.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.urlshortener.domain.ClickEvent;
import com.urlshortener.domain.ShortUrl;
import com.urlshortener.dto.UrlAnalytics;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.AnalyticsRepository;
import com.urlshortener.repository.UrlRepository;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class AnalyticsServiceTest {

    private static final Instant NOW = Instant.parse("2026-08-15T20:00:00Z");

    @Mock
    private AnalyticsRepository analyticsRepository;

    @Mock
    private UrlRepository urlRepository;

    private AnalyticsService analyticsService;

    @BeforeEach
    void setUp() {
        analyticsService = new AnalyticsService(analyticsRepository, urlRepository, Clock.fixed(NOW, ZoneOffset.UTC));
    }

    @Test
    void shouldRecordClickWithCurrentTimestampAndHeaders() {
        analyticsService.recordClick("abc1234", "https://ref.example", "JUnit");

        ArgumentCaptor<ClickEvent> captor = ArgumentCaptor.forClass(ClickEvent.class);
        verify(analyticsRepository).record(captor.capture());
        assertThat(captor.getValue().shortCode()).isEqualTo("abc1234");
        assertThat(captor.getValue().clickedAt()).isEqualTo(NOW);
        assertThat(captor.getValue().referrer()).isEqualTo("https://ref.example");
        assertThat(captor.getValue().userAgent()).isEqualTo("JUnit");
    }

    @Test
    void shouldReturnAnalyticsForExistingShortUrl() {
        ShortUrl shortUrl = ShortUrl.active("abc1234", "https://example.com", NOW, null);
        UrlAnalytics expected = new UrlAnalytics("abc1234", 3, Map.of(LocalDate.parse("2026-08-15"), 3L), NOW);
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));
        when(analyticsRepository.getAnalytics("abc1234")).thenReturn(expected);

        assertThat(analyticsService.getAnalytics("abc1234")).isEqualTo(expected);
    }

    @Test
    void shouldThrowNotFoundForUnknownShortUrlAnalytics() {
        when(urlRepository.findByShortCode("missing")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> analyticsService.getAnalytics("missing"))
                .isInstanceOf(UrlNotFoundException.class);

        verify(analyticsRepository, org.mockito.Mockito.never()).getAnalytics(any());
    }
}
