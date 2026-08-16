package com.urlshortener.integration;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.urlshortener.generator.ShortCodeGenerator;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.concurrent.atomic.AtomicReference;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Primary;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class UrlShortenerLifecycleIntegrationTest {

    private static final Instant NOW = Instant.parse("2026-08-15T20:00:00Z");

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private MutableClock clock;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private ShortCodeGenerator shortCodeGenerator;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        clock.setInstant(NOW);
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();
    }

    @Test
    void shouldCreateRedirectAndReportAnalyticsAcrossLayers() throws Exception {
        when(shortCodeGenerator.generate()).thenReturn("life001");

        MvcResult createResult = mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "url": "https://example.com/products/agentic-engineering"
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.shortCode").value("life001"))
                .andReturn();

        JsonNode body = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String shortCode = body.get("shortCode").asText();

        mockMvc.perform(get("/" + shortCode)
                        .header("Referer", "https://ref.example")
                        .header("User-Agent", "JUnit"))
                .andExpect(status().isFound())
                .andExpect(header().string(HttpHeaders.LOCATION, "https://example.com/products/agentic-engineering"));

        mockMvc.perform(get("/" + shortCode))
                .andExpect(status().isFound())
                .andExpect(header().string(HttpHeaders.LOCATION, "https://example.com/products/agentic-engineering"));

        mockMvc.perform(get("/api/v1/urls/" + shortCode + "/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.shortCode").value(shortCode))
                .andExpect(jsonPath("$.totalClicks").value(2))
                .andExpect(jsonPath("$.clicksByDay.2026-08-15").value(2));
    }

    @Test
    void shouldReturnGoneForExpiredUrlAndNotCountFailedRedirect() throws Exception {
        when(shortCodeGenerator.generate()).thenReturn("expire1");

        mockMvc.perform(post("/api/v1/urls")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "url": "https://example.com/expired",
                                  "expiresAt": "2026-08-15T20:01:00Z"
                                }
                                """))
                .andExpect(status().isCreated());

        clock.setInstant(Instant.parse("2026-08-15T20:02:00Z"));

        mockMvc.perform(get("/expire1"))
                .andExpect(status().isGone())
                .andExpect(jsonPath("$.code").value("URL_EXPIRED"));

        mockMvc.perform(get("/api/v1/urls/expire1/analytics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalClicks").value(0));
    }

    @Test
    void shouldReturnStandardErrorForMissingShortUrl() throws Exception {
        mockMvc.perform(get("/doesNotExist"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value("URL_NOT_FOUND"))
                .andExpect(jsonPath("$.path").value("/doesNotExist"));
    }

    @Test
    void shouldExposeOpenApiDocumentWithCorePaths() throws Exception {
        mockMvc.perform(get("/v3/api-docs"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.paths['/api/v1/urls']").exists())
                .andExpect(jsonPath("$.paths['/{shortCode}']").exists())
                .andExpect(jsonPath("$.paths['/api/v1/urls/{shortCode}/analytics']").exists());
    }

    @TestConfiguration
    static class MutableClockConfiguration {

        @Bean
        @Primary
        MutableClock mutableClock() {
            return new MutableClock(NOW, ZoneOffset.UTC);
        }
    }

    static class MutableClock extends Clock {

        private final AtomicReference<Instant> instant;
        private final ZoneId zone;

        MutableClock(Instant instant, ZoneId zone) {
            this.instant = new AtomicReference<>(instant);
            this.zone = zone;
        }

        void setInstant(Instant instant) {
            this.instant.set(instant);
        }

        @Override
        public ZoneId getZone() {
            return zone;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return new MutableClock(instant.get(), zone);
        }

        @Override
        public Instant instant() {
            return instant.get();
        }
    }
}
