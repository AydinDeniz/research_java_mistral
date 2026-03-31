54
import java.io.IOException;
import java.io.PrintWriter;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import redis.clients.jedis.Jedis;

@WebServlet("/weather")
public class WeatherServlet extends HttpServlet {
    private static final String API_URL = "https://api.weatherapi.com/v1/current.json?key=YOUR_API_KEY&q=";
    private static final String REDIS_HOST = "localhost";
    private static final int REDIS_PORT = 6379;
    private static final int CACHE_TIMEOUT = 300; // 5 minutes

    private Jedis jedis;
    private ScheduledExecutorService scheduler;

    @Override
    public void init() throws ServletException {
        jedis = new Jedis(REDIS_HOST, REDIS_PORT);
        scheduler = Executors.newScheduledThreadPool(1);
        scheduler.scheduleAtFixedRate(this::updateWeatherData, 0, CACHE_TIMEOUT, TimeUnit.SECONDS);
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        resp.setContentType("text/event-stream");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter writer = resp.getWriter();
        String location = req.getParameter("location");

        String weatherData = getWeatherData(location);
        writer.write("data: " + weatherData + "\n\n");
        writer.flush();
    }

    private String getWeatherData(String location) {
        String cachedData = jedis.get(location);
        if (cachedData != null) {
            return cachedData;
        }

        String apiResponse = fetchWeatherDataFromAPI(location);
        jedis.setex(location, CACHE_TIMEOUT, apiResponse);
        return apiResponse;
    }

    private String fetchWeatherDataFromAPI(String location) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + location))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "Error fetching weather data";
        }
    }

    private void updateWeatherData() {
        // Implement logic to update weather data periodically if needed
    }

    @Override
    public void destroy() {
        jedis.close();
        scheduler.shutdown();
    }
}

class WeatherData {
    private String location;
    private String temperature;
    private String condition;

    public WeatherData(String location, String temperature, String condition) {
        this.location = location;
        this.temperature = temperature;
        this.condition = condition;
    }

    public String getLocation() {
        return location;
    }

    public String getTemperature() {
        return temperature;
    }

    public String getCondition() {
        return condition;
    }

    @Override
    public String toString() {
        return "WeatherData{" +
                "location='" + location + '\'' +
                ", temperature='" + temperature + '\'' +
                ", condition='" + condition + '\'' +
                '}';
    }
}

class WeatherAPIClient {
    private static final String API_URL = "https://api.weatherapi.com/v1/current.json?key=YOUR_API_KEY&q=";

    public static String fetchWeatherData(String location) {
        HttpClient client = HttpClient.newHttpClient();
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL + location))
                .build();

        try {
            HttpResponse<String> response = client.send(request, HttpResponse.BodyHandlers.ofString());
            return response.body();
        } catch (IOException | InterruptedException e) {
            e.printStackTrace();
            return "Error fetching weather data";
        }
    }
}

class RedisCache {
    private static final String REDIS_HOST = "localhost";
    private static final int REDIS_PORT = 6379;

    private Jedis jedis;

    public RedisCache() {
        jedis = new Jedis(REDIS_HOST, REDIS_PORT);
    }

    public void cacheData(String key, String value, int timeout) {
        jedis.setex(key, timeout, value);
    }

    public String getCachedData(String key) {
        return jedis.get(key);
    }

    public void close() {
        jedis.close();
    }
}

class SSEHandler {
    public static void sendEvent(HttpServletResponse resp, String data) throws IOException {
        resp.setContentType("text/event-stream");
        resp.setCharacterEncoding("UTF-8");

        PrintWriter writer = resp.getWriter();
        writer.write("data: " + data + "\n\n");
        writer.flush();
    }
}

class WeatherUpdateTask implements Runnable {
    private String location;
    private WeatherAPIClient apiClient;
    private RedisCache cache;

    public WeatherUpdateTask(String location, WeatherAPIClient apiClient, RedisCache cache) {
        this.location = location;
        this.apiClient = apiClient;
        this.cache = cache;
    }

    @Override
    public void run() {
        String weatherData = apiClient.fetchWeatherData(location);
        cache.cacheData(location, weatherData, 300); // Cache for 5 minutes
    }
}

class WeatherServletHelper {
    public static void handleWeatherRequest(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String location = req.getParameter("location");
        WeatherAPIClient apiClient = new WeatherAPIClient();
        RedisCache cache = new RedisCache();

        String cachedData = cache.getCachedData(location);
        if (cachedData != null) {
            SSEHandler.sendEvent(resp, cachedData);
        } else {
            String weatherData = apiClient.fetchWeatherData(location);
            cache.cacheData(location, weatherData, 300); // Cache for 5 minutes
            SSEHandler.sendEvent(resp, weatherData);
        }

        cache.close();
    }
}