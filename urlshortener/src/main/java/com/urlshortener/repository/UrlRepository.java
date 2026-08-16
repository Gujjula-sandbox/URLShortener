package com.urlshortener.repository;

import com.urlshortener.domain.ShortUrl;
import java.util.Collection;
import java.util.Optional;

public interface UrlRepository {

    Optional<ShortUrl> findByShortCode(String shortCode);

    boolean saveIfAbsent(ShortUrl shortUrl);

    void delete(String shortCode);

    Collection<ShortUrl> findAll();
}
