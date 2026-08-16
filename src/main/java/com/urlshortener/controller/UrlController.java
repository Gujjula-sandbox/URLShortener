package com.urlshortener.controller;

import com.urlshortener.config.ShortUrlProperties;
import com.urlshortener.domain.ShortUrl;
import com.urlshortener.dto.CreateShortUrlRequest;
import com.urlshortener.dto.ShortUrlResponse;
import com.urlshortener.dto.UrlAnalytics;
import com.urlshortener.service.AnalyticsService;
import com.urlshortener.service.UrlShorteningService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(path = "/api/v1/urls", produces = MediaType.APPLICATION_JSON_VALUE)
@Tag(name = "URLs")
public class UrlController {

    private final UrlShorteningService urlShorteningService;
    private final AnalyticsService analyticsService;
    private final ShortUrlProperties shortUrlProperties;

    public UrlController(
            UrlShorteningService urlShorteningService,
            AnalyticsService analyticsService,
            ShortUrlProperties shortUrlProperties
    ) {
        this.urlShorteningService = urlShorteningService;
        this.analyticsService = analyticsService;
        this.shortUrlProperties = shortUrlProperties;
    }

    @PostMapping(consumes = MediaType.APPLICATION_JSON_VALUE)
    @Operation(
            summary = "Create a shortened URL",
            description = "Creates a shortened URL with a generated 7-character Base62 code. Expiration is optional.",
            requestBody = @io.swagger.v3.oas.annotations.parameters.RequestBody(
                    content = @Content(
                            schema = @Schema(implementation = CreateShortUrlRequest.class),
                            examples = {
                                    @ExampleObject(
                                            name = "No expiration",
                                            value = "{\"url\":\"https://example.com/products/agentic-engineering\"}"
                                    ),
                                    @ExampleObject(
                                            name = "With expiration",
                                            value = "{\"url\":\"https://example.com/products/agentic-engineering\",\"expiresAt\":\"2026-12-31T23:59:59Z\"}"
                                    )
                            }
                    )
            ),
            responses = {
                    @ApiResponse(responseCode = "201", description = "Short URL created"),
                    @ApiResponse(responseCode = "400", description = "Invalid request", content = @Content(schema = @Schema(implementation = com.urlshortener.dto.ApiError.class))),
                    @ApiResponse(responseCode = "503", description = "Could not generate a unique code", content = @Content(schema = @Schema(implementation = com.urlshortener.dto.ApiError.class)))
            }
    )
    public ResponseEntity<ShortUrlResponse> create(@Valid @RequestBody CreateShortUrlRequest request) {
        ShortUrl shortUrl = urlShorteningService.createShortUrl(request.url(), request.expiresAt());
        String publicShortUrl = shortUrlProperties.baseUrl() + "/" + shortUrl.getShortCode();

        ShortUrlResponse response = new ShortUrlResponse(
                shortUrl.getShortCode(),
                publicShortUrl,
                shortUrl.getOriginalUrl(),
                shortUrl.getCreatedAt(),
                shortUrl.getExpiresAt()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .location(URI.create(publicShortUrl))
                .body(response);
    }

    @GetMapping("/{shortCode}/analytics")
    @Operation(
            summary = "Get URL analytics",
            description = "Returns aggregated click analytics for an existing short URL.",
            responses = {
                    @ApiResponse(responseCode = "200", description = "Analytics returned"),
                    @ApiResponse(responseCode = "404", description = "Short URL not found", content = @Content(schema = @Schema(implementation = com.urlshortener.dto.ApiError.class)))
            }
    )
    public ResponseEntity<UrlAnalytics> analytics(@PathVariable String shortCode) {
        return ResponseEntity.ok(analyticsService.getAnalytics(shortCode));
    }
}
