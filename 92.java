import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;

public class HttpUtility {

    public static HttpResponse<String> sendGetRequest(String url, String trustManagerClassName) throws Exception {
        HttpClient client = getHttpClient(trustManagerClassName);
        HttpRequest request = HttpRequest.newBuilder(URI.create(url)).GET().build();
        return client.send(request, HttpResponse.BodyHandlers.ofString());
    }

    private static HttpClient getHttpClient(String trustManagerClassName) throws Exception {
        if (trustManagerClassName != null) {
            TrustManager[] trustManagers = getCustomTrustManagers(trustManagerClassName);
            SSLContext sslContext = getSSLContext(trustManagers);
            return HttpClient.newBuilder().sslContext(sslContext).build();
        } else {
            return HttpClient.newHttpClient();
        }
    }

    private static TrustManager[] getCustomTrustManagers(String trustManagerClassName) throws Exception {
        Class<?> clazz = Class.forName(trustManagerClassName);
        Object trustManager = clazz.getConstructor().newInstance();
        return new TrustManager[]{(X509TrustManager) trustManager};
    }

    private static SSLContext getSSLContext(TrustManager[] trustManagers) throws NoSuchAlgorithmException, KeyManagementException {
        SSLContext sslContext = SSLContext.getInstance("TLS");
        sslContext.init(null, trustManagers, new SecureRandom());
        return sslContext;
    }

    public static void main(String[] args) throws Exception {
        String url = "https://example.com";
        String trustManagerClassName = "com.example.CustomX509TrustManager";
        HttpResponse<String> response = sendGetRequest(url, trustManagerClassName);
        System.out.println(response.body());
    }
}