package eu.europeana.dsp.connector.controlplane.catalog.spi.dereference;


import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import java.time.Duration;
import java.util.Set;

/**
 * Lightweight generic cache for storing dereferenced or computed responses by string key.
 *
 * Entries are backed by a Caffeine cache with a bounded maximum weight and expire
 * after a fixed write-based duration. Cached values can be retrieved, inserted,
 * invalidated individually, or cleared in full.
 *
 * Null values are not stored.
 *
 * @param <T> type of values stored in the cache
 */
public class ResponseCache<T> {

    private final Cache<String, T> cache;

    public ResponseCache() {
        this.cache = Caffeine.newBuilder()
                .maximumWeight(50_000)
                .weigher((String key, T value) -> 100)
                .expireAfterWrite(Duration.ofDays(1))
                .build();
    }

    public T get(String key) {
        return cache.getIfPresent(key);
    }

    public void put(String key, T value) {
        if (value != null) {
            cache.put(key, value);
        }
    }

    public Set<String> getAllPresentKeys() {
        return cache.asMap().keySet();
    }

    public void invalidate(String key) {
        cache.invalidate(key);
    }

    public void clear() {
        cache.invalidateAll();
    }
}
