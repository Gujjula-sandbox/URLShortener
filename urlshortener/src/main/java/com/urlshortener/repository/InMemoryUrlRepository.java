package com.urlshortener.repository;

import com.urlshortener.domain.ShortUrl;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import org.springframework.stereotype.Repository;

@Repository
public class InMemoryUrlRepository implements UrlRepository {

    private final ConcurrentMap<String, ShortUrl> urls = new ConcurrentHashMap<>();

    @Override
    public Optional<ShortUrl> findByShortCode(String shortCode) {
        return Optional.ofNullable(urls.get(shortCode));
    }

    @Override
    public boolean saveIfAbsent(ShortUrl shortUrl) {
        ShortUrl existing = urls.putIfAbsent(shortUrl.getShortCode(), shortUrl);
        return existing == null;
    }

    @Override
    public void delete(String shortCode) {
        urls.remove(shortCode);
    }

    @Override
    public Collection<ShortUrl> findAll() {
        return List.copyOf(urls.values());
    }
}
