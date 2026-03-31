import java.util.concurrent.Callable;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;

import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.cache.RemovalListener;
import com.google.common.cache.RemovalNotification;

import redis.clients.jedis.Jedis;
import redis.clients.jedis.JedisPool;
import redis.clients.jedis.JedisPoolConfig;

public class CacheAbstractionLayer {
    private final CacheBackend backend;
    private final LoadingCache<String, String> cache;
    private final ConcurrentMap<String, Long> hitCount = new ConcurrentHashMap<>();
    private final ConcurrentMap<String, Long> missCount = new ConcurrentHashMap<>();

    public CacheAbstractionLayer(CacheBackend backend) {
        this.backend = backend;
        this.cache = CacheBuilder.newBuilder()
                .maximumSize(1000)
                .expireAfterWrite(1, TimeUnit.HOURS)
                .removalListener(new RemovalListener<String, String>() {
                    @Override
                    public void onRemoval(RemovalNotification<String, String> notification) {
                        backend.remove(notification.getKey());
                    }
                })
                .build(new CacheLoader<String, String>() {
                    @Override
                    public String load(String key) throws Exception {
                        return backend.get(key);
                    }
                });
    }

    public String get(String key) {
        try {
            String value = cache.get(key);
            hitCount.put(key, hitCount.getOrDefault(key, 0L) + 1);
            return value;
        } catch (ExecutionException e) {
            missCount.put(key, missCount.getOrDefault(key, 0L) + 1);
            return null;
        }
    }

    public void put(String key, String value) {
        cache.put(key, value);
        backend.put(key, value);
    }

    public void remove(String key) {
        cache.invalidate(key);
        backend.remove(key);
    }

    public long getHitCount(String key) {
        return hitCount.getOrDefault(key, 0L);
    }

    public long getMissCount(String key) {
        return missCount.getOrDefault(key, 0L);
    }

    public interface CacheBackend {
        String get(String key);

        void put(String key, String value);

        void remove(String key);
    }

    public static class InMemoryBackend implements CacheBackend {
        private final ConcurrentMap<String, String> store = new ConcurrentHashMap<>();

        @Override
        public String get(String key) {
            return store.get(key);
        }

        @Override
        public void put(String key, String value) {
            store.put(key, value);
        }

        @Override
        public void remove(String key) {
            store.remove(key);
        }
    }

    public static class RedisBackend implements CacheBackend {
        private final JedisPool pool;

        public RedisBackend(String host, int port) {
            JedisPoolConfig config = new JedisPoolConfig();
            config.setMaxTotal(100);
            config.setMaxIdle(100);
            config.setMinIdle(10);
            config.setTestOnBorrow(true);
            pool = new JedisPool(config, host, port);
        }

        @Override
        public String get(String key) {
            try (Jedis jedis = pool.getResource()) {
                return jedis.get(key);
            }
        }

        @Override
        public void put(String key, String value) {
            try (Jedis jedis = pool.getResource()) {
                jedis.set(key, value);
            }
        }

        @Override
        public void remove(String key) {
            try (Jedis jedis = pool.getResource()) {
                jedis.del(key);
            }
        }
    }

    public static class FileBackend implements CacheBackend {
        private final String directory;

        public FileBackend(String directory) {
            this.directory = directory;
        }

        @Override
        public String get(String key) {
            // implement file-based get
            return null;
        }

        @Override
        public void put(String key, String value) {
            // implement file-based put
        }

        @Override
        public void remove(String key) {
            // implement file-based remove
        }
    }
}