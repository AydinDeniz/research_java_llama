import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class PublicRestApiClient {
    private static final String API_URL = "https://api.example.com/data";
    private static final Duration CACHE_EXPIRATION = Duration.ofMinutes(30);
    private static final ConcurrentHashMap<String, CachedResponse> cache = new ConcurrentHashMap<>();
    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public static String getData() throws IOException, InterruptedException {
        String cacheKey = API_URL;
        CachedResponse cachedResponse = cache.get(cacheKey);
        if (cachedResponse != null && cachedResponse.isFresh()) {
            return cachedResponse.getResponse();
        }

        HttpRequest request = HttpRequest.newBuilder(URI.create(API_URL)).GET().build();
        HttpResponse<String> response = HttpClient.newHttpClient().send(request, HttpResponse.BodyHandlers.ofString());
        String responseBody = response.body();

        CachedResponse newCachedResponse = new CachedResponse(responseBody, Instant.now());
        cache.put(cacheKey, newCachedResponse);

        // Refresh expired data asynchronously
        executor.submit(() -> refreshExpiredData(cacheKey));

        return responseBody;
    }

    private static void refreshExpiredData(String cacheKey) {
        try {
            TimeUnit.SECONDS.sleep(CACHE_EXPIRATION.getSeconds());
            cache.remove(cacheKey);
            getData(); // refresh data by calling getData() again
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        } catch (IOException | InterruptedException e) {
            System.out.println("Error refreshing expired data: " + e.getMessage());
        }
    }

    private static class CachedResponse {
        private final String response;
        private final Instant timestamp;

        public CachedResponse(String response, Instant timestamp) {
            this.response = response;
            this.timestamp = timestamp;
        }

        public boolean isFresh() {
            return Duration.between(timestamp, Instant.now()).compareTo(CACHE_EXPIRATION) < 0;
        }

        public String getResponse() {
            return response;
        }
    }
}
import java.io.IOException;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;

public class PublicRestApiClientExample {
    public static void main(String[] args) throws IOException, InterruptedException {
        String data = PublicRestApiClient.getData();
        System.out.println(data);
    }
}
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class PublicRestApiClientInitializer {
    public static void init() {
        ExecutorService executor = Executors.newSingleThreadExecutor();
        // ...
    }
}