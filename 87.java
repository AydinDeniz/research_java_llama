// 87_RestClient.java

import java.io.*;
import java.net.*;
import java.util.*;
import org.json.*;

public class RestClient {
    private final URL url;
    private final HttpURLConnection connection;

    public RestClient(String url) throws MalformedURLException, IOException {
        this.url = new URL(url);
        this.connection = (HttpURLConnection) this.url.openConnection();
    }

    public void get() throws IOException {
        connection.setRequestMethod("GET");
        int responseCode = connection.getResponseCode();
        if (responseCode == 200) {
            String response = readResponse(connection.getInputStream());
            JSONObject jsonObject = new JSONObject(response);
            System.out.println(jsonObject.toString(4));
        } else {
            System.out.println("Error: " + responseCode);
        }
    }

    public void post(String data) throws IOException {
        connection.setRequestMethod("POST");
        connection.setRequestProperty("Content-Type", "application/json");
        connection.setDoOutput(true);
        try (OutputStream outputStream = connection.getOutputStream()) {
            outputStream.write(data.getBytes());
        }
        int responseCode = connection.getResponseCode();
        if (responseCode == 200) {
            String response = readResponse(connection.getInputStream());
            JSONObject jsonObject = new JSONObject(response);
            System.out.println(jsonObject.toString(4));
        } else {
            System.out.println("Error: " + responseCode);
        }
    }

    private String readResponse(InputStream inputStream) throws IOException {
        StringBuilder response = new StringBuilder();
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(inputStream))) {
            String line;
            while ((line = reader.readLine()) != null) {
                response.append(line).append("\n");
            }
        }
        return response.toString();
    }

    public static void main(String[] args) throws MalformedURLException, IOException {
        RestClient client = new RestClient("https://jsonplaceholder.typicode.com/posts");
        client.get();

        String postData = "{\"title\":\"My Post\",\"body\":\"This is my post\"}";
        client.post(postData);
    }
}