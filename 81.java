import org.apache.http.HttpEntity;
import org.apache.http.client.methods.CloseableHttpResponse;
import org.apache.http.client.methods.HttpGet;
import org.apache.http.impl.client.CloseableHttpClient;
import org.apache.http.impl.client.HttpClients;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FileDownloaderService {

    private static final String BASE_DIR = "downloads";
    private static final int THREAD_POOL_SIZE = 10;

    public static void main(String[] args) {
        String[] urls = {
            "https://example.com/image.jpg",
            "https://example.com/document.pdf",
            "https://example.com/video.mp4"
        };

        FileDownloaderService service = new FileDownloaderService();
        service.downloadFiles(urls);
    }

    public void downloadFiles(String[] urls) {
        ExecutorService executor = Executors.newFixedThreadPool(THREAD_POOL_SIZE);

        for (String url : urls) {
            executor.submit(() -> {
                try {
                    downloadFile(url);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }

        executor.shutdown();
    }

    private void downloadFile(String url) throws IOException {
        CloseableHttpClient httpClient = HttpClients.createDefault();
        HttpGet request = new HttpGet(url);
        CloseableHttpResponse response = httpClient.execute(request);

        try {
            HttpEntity entity = response.getEntity();
            if (entity != null) {
                String fileName = url.substring(url.lastIndexOf('/') + 1);
                String fileType = fileName.substring(fileName.lastIndexOf('.') + 1);
                Path filePath = Paths.get(BASE_DIR, fileType, fileName);

                Files.createDirectories(filePath.getParent());

                try (InputStream inputStream = entity.getContent();
                     FileOutputStream outputStream = new FileOutputStream(filePath.toFile())) {

                    byte[] buffer = new byte[4096];
                    int bytesRead;
                    while ((bytesRead = inputStream.read(buffer)) != -1) {
                        outputStream.write(buffer, 0, bytesRead);
                    }
                }

                System.out.println("Downloaded: " + filePath);
            }
        } finally {
            response.close();
            httpClient.close();
        }
    }
}