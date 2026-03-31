import java.time.LocalDateTime;

public class CachedResponse {
    private String data;
    private LocalDateTime timestamp;

    public CachedResponse(String data, LocalDateTime timestamp) {
        this.data = data;
        this.timestamp = timestamp;
    }

    public String getData() {
        return data;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }
}
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.concurrent.ConcurrentHashMap;

public class CacheManager {
    private static final Duration EXPIRATION_TIME = Duration.ofMinutes(5);
    private ConcurrentHashMap<String, CachedResponse> cache = new ConcurrentHashMap<>();

    public CachedResponse getCachedResponse(String key) {
        CachedResponse cachedResponse = cache.get(key);
        if (cachedResponse != null && isValid(cachedResponse)) {
            return cachedResponse;
        }
        return null;
    }

    public void putCachedResponse(String key, CachedResponse cachedResponse) {
        cache.put(key, cachedResponse);
    }

    private boolean isValid(CachedResponse cachedResponse) {
        return Duration.between(cachedResponse.getTimestamp(), LocalDateTime.now()).compareTo(EXPIRATION_TIME) < 0;
    }
}
import com.google.gson.Gson;
import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalDateTime;
import java.util.stream.Collectors;

public class APIClient {
    private static final String API_URL = "https://api.example.com/data";
    private CacheManager cacheManager = new CacheManager();

    public String getData(String key) {
        CachedResponse cachedResponse = cacheManager.getCachedResponse(key);
        if (cachedResponse != null) {
            return cachedResponse.getData();
        }

        new Thread(() -> {
            String data = fetchDataFromAPI();
            CachedResponse newCachedResponse = new CachedResponse(data, LocalDateTime.now());
            cacheManager.putCachedResponse(key, newCachedResponse);
        }).start();

        return "Data is being fetched asynchronously.";
    }

    private String fetchDataFromAPI() {
        try (CloseableHttpClient httpClient = HttpClients.createDefault()) {
            HttpGet request = new HttpGet(API_URL);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                HttpEntity entity = response.getEntity();
                if (entity != null) {
                    try (BufferedReader reader = new BufferedReader(new InputStreamReader(entity.getContent()))) {
                        return reader.lines().collect(Collectors.joining("\n"));
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
public class Main {
    public static void main(String[] args) {
        APIClient apiClient = new APIClient();

        // Fetch data (this will be cached)
        System.out.println(apiClient.getData("data1"));

        // Fetch data again (this will be retrieved from cache)
        System.out.println(apiClient.getData("data1"));

        // Wait for a few seconds to let the asynchronous thread complete
        try {
            Thread.sleep(6000);
        } catch (InterruptedException e) {
            e.printStackTrace();
        }

        // Fetch data again (this will be retrieved from cache)
        System.out.println(apiClient.getData("data1"));
    }
}