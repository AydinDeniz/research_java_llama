// 80_ExpiringCache.java

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class ExpiringCache<K, V> {
    private final ConcurrentHashMap<K, CacheEntry<V>> cache;
    private final ScheduledExecutorService scheduler;
    private final long timeout;

    public ExpiringCache(long timeout) {
        this.cache = new ConcurrentHashMap<>();
        this.scheduler = Executors.newSingleThreadScheduledExecutor();
        this.timeout = timeout;
    }

    public void put(K key, V value) {
        CacheEntry<V> entry = new CacheEntry<>(value);
        cache.put(key, entry);
        scheduleExpiration(key);
    }

    public V get(K key) {
        CacheEntry<V> entry = cache.get(key);
        if (entry != null) {
            return entry.value;
        }
        return null;
    }

    private void scheduleExpiration(K key) {
        scheduler.schedule(() -> {
            cache.remove(key);
        }, timeout, TimeUnit.MILLISECONDS);
    }

    private static class CacheEntry<V> {
        final V value;

        CacheEntry(V value) {
            this.value = value;
        }
    }

    public static void main(String[] args) {
        ExpiringCache<String, String> cache = new ExpiringCache<>(10000); // 10 seconds
        cache.put("key", "value");
        System.out.println(cache.get("key")); // prints "value"
        try {
            Thread.sleep(11000);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println(cache.get("key")); // prints null
    }
}