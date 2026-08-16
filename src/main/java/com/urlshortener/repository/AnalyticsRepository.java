package com.urlshortener.repository;

import com.urlshortener.domain.ClickEvent;
import com.urlshortener.dto.UrlAnalytics;

public interface AnalyticsRepository {

    void record(ClickEvent event);

    UrlAnalytics getAnalytics(String shortCode);
}
