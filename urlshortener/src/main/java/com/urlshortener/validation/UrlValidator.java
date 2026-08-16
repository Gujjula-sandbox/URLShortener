package com.urlshortener.validation;

import com.urlshortener.exception.InvalidUrlException;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.Locale;
import org.springframework.stereotype.Component;

@Component
public class UrlValidator {

    private static final String HTTP = "http";
    private static final String HTTPS = "https";
    private static final String INVALID_URL_MESSAGE = "Only valid HTTP and HTTPS URLs are supported.";

    public void validate(String url) {
        if (url == null || url.isBlank()) {
            throw new InvalidUrlException(INVALID_URL_MESSAGE);
        }

        URI uri;
        try {
            uri = new URI(url);
        } catch (URISyntaxException ex) {
            throw new InvalidUrlException(INVALID_URL_MESSAGE);
        }

        String scheme = uri.getScheme();
        if (scheme == null) {
            throw new InvalidUrlException(INVALID_URL_MESSAGE);
        }

        String normalizedScheme = scheme.toLowerCase(Locale.ROOT);
        if (!HTTP.equals(normalizedScheme) && !HTTPS.equals(normalizedScheme)) {
            throw new InvalidUrlException(INVALID_URL_MESSAGE);
        }

        if (uri.getHost() == null || uri.getHost().isBlank()) {
            throw new InvalidUrlException(INVALID_URL_MESSAGE);
        }
    }
}
