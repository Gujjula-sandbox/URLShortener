package com.urlshortener.validation;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.urlshortener.exception.InvalidUrlException;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

class UrlValidatorTest {

    private final UrlValidator validator = new UrlValidator();

    @ParameterizedTest
    @ValueSource(strings = {
            "https://example.com",
            "http://example.com/path",
            "https://example.com/products?id=123",
            "https://sub.example.com/a/b?x=1&y=2"
    })
    void shouldAcceptHttpAndHttpsUrlsWithHosts(String url) {
        assertThatCode(() -> validator.validate(url)).doesNotThrowAnyException();
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "",
            " ",
            "google.com",
            "example",
            "javascript:alert(1)",
            "file:///tmp/test",
            "ftp://example.com/file",
            "mailto:user@example.com",
            "://invalid",
            "https:///missing-host"
    })
    void shouldRejectInvalidOrUnsupportedUrls(String url) {
        assertThatThrownBy(() -> validator.validate(url))
                .isInstanceOf(InvalidUrlException.class);
    }
}
