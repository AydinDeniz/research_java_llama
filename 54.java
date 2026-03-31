import java.io.IOException;
import java.util.concurrent.TimeUnit;

import javax.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

@RestController
public class WeatherController {
    private static final String WEATHER_API_URL = "https://api.openweathermap.org/data/2.5/weather";
    private static final String API_KEY = "YOUR_API_KEY";
    private static final String REDIS_KEY = "weather_data";

    @Autowired
    private RedisTemplate<String, String> redisTemplate;

    @GetMapping("/weather")
    public ResponseEntity<SseEmitter> getWeather(HttpServletResponse response) {
        SseEmitter emitter = new SseEmitter();
        response.setContentType("text/event-stream");
        response.setCharacterEncoding("UTF-8");

        // Get weather data from Redis
        String weatherData = redisTemplate.opsForValue().get(REDIS_KEY);
        if (weatherData != null) {
            sendWeatherData(emitter, weatherData);
        }

        // Update weather data every 5 minutes
        updateWeatherData(emitter);

        return ResponseEntity.status(HttpStatus.OK).body(emitter);
    }

    private void updateWeatherData(SseEmitter emitter) {
        // Create an OkHttp client
        OkHttpClient client = new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .writeTimeout(10, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build();

        // Create a request to the weather API
        Request request = new Request.Builder()
                .url(WEATHER_API_URL + "?q=London&appid=" + API_KEY)
                .build();

        // Execute the request and get the response
        try (Response response = client.newCall(request).execute()) {
            if (response.isSuccessful()) {
                // Get the weather data from the response
                String weatherData = response.body().string();

                // Cache the weather data in Redis
                redisTemplate.opsForValue().set(REDIS_KEY, weatherData, 5, TimeUnit.MINUTES);

                // Send the weather data to the client
                sendWeatherData(emitter, weatherData);
            } else {
                System.out.println("Error: " + response.code());
            }
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private void sendWeatherData(SseEmitter emitter, String weatherData) {
        try {
            // Parse the weather data as JSON
            JsonNode jsonNode = new ObjectMapper().readTree(weatherData);

            // Extract the temperature and humidity
            double temperature = jsonNode.get("main").get("temp").asDouble();
            double humidity = jsonNode.get("main").get("humidity").asDouble();

            // Send the temperature and humidity to the client
            emitter.send("temperature: " + temperature);
            emitter.send("humidity: " + humidity);
        } catch (IOException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}