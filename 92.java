import org.apache.http.HttpEntity;
import org.apache.http.HttpResponse;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.conn.ssl.NoopHostnameVerifier;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;
import org.apache.http.ssl.SSLContextBuilder;
import org.apache.http.util.EntityUtils;

import javax.net.ssl.SSLContext;
import javax.net.ssl.TrustManager;
import javax.net.ssl.X509TrustManager;
import java.io.IOException;
import java.security.KeyManagementException;
import java.security.NoSuchAlgorithmException;
import java.security.cert.X509Certificate;

public class HttpClientUtility {

    public static void main(String[] args) {
        String targetUrl = "https://example.com";
        String trustManagerClassName = "com.example.CustomTrustManager";

        try {
            String response = sendGetRequest(targetUrl, trustManagerClassName);
            System.out.println("Response: " + response);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static String sendGetRequest(String url, String trustManagerClassName) throws IOException, NoSuchAlgorithmException, KeyManagementException, ClassNotFoundException, InstantiationException, IllegalAccessException {
        SSLContext sslContext = SSLContext.getInstance("TLS");

        if (trustManagerClassName != null && !trustManagerClassName.isEmpty()) {
            Class<?> trustManagerClass = Class.forName(trustManagerClassName);
            TrustManager trustManager = (TrustManager) trustManagerClass.getDeclaredConstructor().newInstance();
            sslContext.init(null, new TrustManager[]{trustManager}, null);
        } else {
            sslContext.init(null, null, null);
        }

        try (CloseableHttpClient httpClient = HttpClients.custom()
                .setSSLContext(sslContext)
                .setSSLHostnameVerifier(NoopHostnameVerifier.INSTANCE)
                .build()) {

            HttpGet request = new HttpGet(url);
            try (CloseableHttpResponse response = httpClient.execute(request)) {
                HttpEntity entity = response.getEntity();
                return entity != null ? EntityUtils.toString(entity) : null;
            }
        }
    }
}
import javax.net.ssl.X509TrustManager;
import java.security.cert.X509Certificate;

public class CustomTrustManager implements X509TrustManager {

    @Override
    public void checkClientTrusted(X509Certificate[] chain, String authType) {
        // Implement custom client trust logic
    }

    @Override
    public void checkServerTrusted(X509Certificate[] chain, String authType) {
        // Implement custom server trust logic
    }

    @Override
    public X509Certificate[] getAcceptedIssuers() {
        return new X509Certificate[0];
    }
}