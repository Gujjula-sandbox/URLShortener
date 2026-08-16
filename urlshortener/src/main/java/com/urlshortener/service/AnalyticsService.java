package com.urlshortener.service;

import com.urlshortener.domain.ClickEvent;
import com.urlshortener.dto.UrlAnalytics;
import com.urlshortener.exception.UrlNotFoundException;
import com.urlshortener.repository.AnalyticsRepository;
import com.urlshortener.repository.UrlRepository;
import java.time.Clock;
import java.time.Instant;
import org.springframework.stereotype.Service;

@Service
public class AnalyticsService {

    private final AnalyticsRepository analyticsRepository;
    private final UrlRepository urlRepository;
    private final Clock clock;

    public AnalyticsService(AnalyticsRepository analyticsRepository, UrlRepository urlRepository, Clock clock) {
        this.analyticsRepository = analyticsRepository;
        this.urlRepository = urlRepository;
        this.clock = clock;
    }

    public void recordClick(String shortCode, String referrer, String userAgent) {
        analyticsRepository.record(new ClickEvent(shortCode, Instant.now(clock), referrer, userAgent));
    }

    public UrlAnalytics getAnalytics(String shortCode) {
        if (urlRepository.findByShortCode(shortCode).isEmpty()) {
            throw new UrlNotFoundException("The requested short URL does not exist.");
        }
        return analyticsRepository.getAnalytics(shortCode);
    }
}
