package com.urlshortener.controller;

import static org.hamcrest.Matchers.notNullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.urlshortener.domain.ShortUrl;
import com.urlshortener.domain.UrlStatus;
import com.urlshortener.dto.UrlAnalytics;
import com.urlshortener.generator.ShortCodeGenerator;
import com.urlshortener.repository.AnalyticsRepository;
import com.urlshortener.repository.UrlRepository;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentMatchers;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class UrlControllerTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    private MockMvc mockMvc;

    @MockitoBean
    private ShortCodeGenerator shortCodeGenerator;

    @MockitoBean
    private UrlRepository urlRepository;

    @MockitoBean
    private AnalyticsRepository analyticsRepository;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void successfulUrlCreationReturnsCreatedResponse() throws Exception {
        when(shortCodeGenerator.generate()).thenReturn("abc1234");
        when(urlRepository.saveIfAbsent(any(ShortUrl.class))).thenReturn(true);

        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "url": "https://example.com/test"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(header().string(HttpHeaders.LOCATION, "http://localhost:8080/abc1234"))
                .andExpect(jsonPath("$.shortCode").value("abc1234"))
                .andExpect(jsonPath("$.shortUrl").value("http://localhost:8080/abc1234"))
                .andExpect(jsonPath("$.originalUrl").value("https://example.com/test"))
                .andExpect(jsonPath("$.createdAt", notNullValue()));
    }

    @Test
    void blankUrlReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "url": ""
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
    }

    @Test
    void unsupportedSchemeReturnsInvalidUrl() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "url": "ftp://example.com"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_URL"));
    }

    @Test
    void invalidExpirationReturnsBadRequest() throws Exception {
        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "url": "https://example.com/test",
                                  "expiresAt": "2000-01-01T00:00:00Z"
                                }
                                """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value("INVALID_EXPIRATION"));
    }

    @Test
    void collisionExhaustionReturnsServiceUnavailable() throws Exception {
        when(shortCodeGenerator.generate()).thenReturn("abc1234", "def5678", "ghi9012", "jkl3456", "mno7890");
        when(urlRepository.saveIfAbsent(ArgumentMatchers.any(ShortUrl.class))).thenReturn(false);

        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "url": "https://example.com/test"
                                }
                                """))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.code").value("SHORT_CODE_GENERATION_FAILED"));
    }

    @Test
    void shortUrlRedirectsToOriginalUrl() throws Exception {
        ShortUrl shortUrl = ShortUrl.active(
                "abc1234",
                "https://www.youtube.com/results?search_query=all+rise+blue+",
                Instant.parse("2026-08-15T20:00:00Z"),
                null
        );
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));

        mockMvc.perform(get("/abc1234"))
                .andExpect(status().isFound())
                .andExpect(header().string(
                        HttpHeaders.LOCATION,
                        "https://www.youtube.com/results?search_query=all+rise+blue+"
                ));
    }

    @Test
    void missingShortUrlReturnsNotFound() throws Exception {
        when(urlRepository.findByShortCode("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/missing"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("URL_NOT_FOUND"));
    }

    @Test
    void expiredShortUrlReturnsGone() throws Exception {
        ShortUrl shortUrl = ShortUrl.active(
                "abc1234",
                "https://example.com",
                Instant.parse("2026-08-15T20:00:00Z"),
                Instant.parse("2000-01-01T00:00:00Z")
        );
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));

        mockMvc.perform(get("/abc1234"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.code").value("URL_EXPIRED"));
    }

    @Test
    void disabledShortUrlReturnsGone() throws Exception {
        ShortUrl shortUrl = new ShortUrl(
                "abc1234",
                "https://example.com",
                Instant.parse("2026-08-15T20:00:00Z"),
                null,
                UrlStatus.DISABLED
        );
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));

        mockMvc.perform(get("/abc1234"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.code").value("URL_DISABLED"));
    }

    @Test
    void analyticsEndpointReturnsAggregatedAnalytics() throws Exception {
        ShortUrl shortUrl = ShortUrl.active("abc1234", "https://example.com", Instant.parse("2026-08-15T20:00:00Z"), null);
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));
        when(analyticsRepository.getAnalytics("abc1234")).thenReturn(new UrlAnalytics(
                "abc1234",
                2,
                Map.of(LocalDate.parse("2026-08-15"), 2L),
                Instant.parse("2026-08-15T20:00:00Z")
        ));

        mockMvc.perform(get("/api/v1/urls/abc1234/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value("abc1234"))
                .andExpect(jsonPath("$.totalClicks").value(2))
                .andExpect(jsonPath("$.clicksByDay.2026-08-15").value(2));
    }

    @Test
    void unknownUrlAnalyticsRequestReturnsNotFound() throws Exception {
        when(urlRepository.findByShortCode("missing")).thenReturn(Optional.empty());

        mockMvc.perform(get("/api/v1/urls/missing/analytics"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("URL_NOT_FOUND"));
    }

    @Test
    void redirectStillSucceedsWhenAnalyticsRecordingFails() throws Exception {
        ShortUrl shortUrl = ShortUrl.active("abc1234", "https://example.com", Instant.parse("2026-08-15T20:00:00Z"), null);
        when(urlRepository.findByShortCode("abc1234")).thenReturn(Optional.of(shortUrl));
        Mockito.doThrow(new RuntimeException("analytics unavailable"))
                .when(analyticsRepository)
                .record(ArgumentMatchers.any());

        mockMvc.perform(get("/abc1234")
                        .header("Referer", "https://ref.example")
                        .header("User-Agent", "JUnit"))
                .andExpect(status().isFound())
                .andExpect(header().string(HttpHeaders.LOCATION, "https://example.com"));
    }
}
