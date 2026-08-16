package com.urlshortener.controller;

import com.urlshortener.service.AnalyticsService;
import com.urlshortener.service.RedirectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import java.net.URI;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

@RestController
@Tag(name = "Redirects")
public class RedirectController {

    private static final Logger log = LoggerFactory.getLogger(RedirectController.class);

    private final RedirectService redirectService;
    private final AnalyticsService analyticsService;

    public RedirectController(RedirectService redirectService, AnalyticsService analyticsService) {
        this.redirectService = redirectService;
        this.analyticsService = analyticsService;
    }

    @GetMapping("/{shortCode:[0-9a-zA-Z]{7,64}}")
    @Operation(
            summary = "Redirect to original URL",
            description = "Resolves a short code and redirects to the original destination. Swagger UI may display redirects differently depending on browser behavior.",
            responses = {
                    @ApiResponse(responseCode = "302", description = "Redirect to original URL", content = @Content),
                    @ApiResponse(responseCode = "404", description = "Short URL not found", content = @Content(schema = @Schema(implementation = com.urlshortener.dto.ApiError.class))),
                    @ApiResponse(responseCode = "410", description = "Short URL expired or disabled", content = @Content(schema = @Schema(implementation = com.urlshortener.dto.ApiError.class)))
            }
    )
    public ResponseEntity<Void> redirect(@PathVariable String shortCode, HttpServletRequest request) {
        String destinationUrl = redirectService.getDestinationUrl(shortCode);
        recordAnalytics(shortCode, request);
        return ResponseEntity.status(HttpStatus.FOUND)
                .location(URI.create(destinationUrl))
                .build();
    }

    private void recordAnalytics(String shortCode, HttpServletRequest request) {
        try {
            analyticsService.recordClick(shortCode, request.getHeader("Referer"), request.getHeader("User-Agent"));
        } catch (RuntimeException ex) {
            log.warn("Failed to record redirect analytics for shortCode={}", shortCode, ex);
        }
    }
}
