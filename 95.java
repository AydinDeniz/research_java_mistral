import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import com.amazonaws.services.s3.AmazonS3;
import com.amazonaws.services.s3.AmazonS3ClientBuilder;
import com.amazonaws.services.s3.model.PutObjectRequest;
import net.coobird.thumbnailator.Thumbnails;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;

@SpringBootApplication
public class ImageProcessingApplication {
    public static void main(String[] args) {
        SpringApplication.run(ImageProcessingApplication.class, args);
    }
}

@RestController
@RequestMapping("/images")
class ImageController {

    private final AmazonS3 s3Client = AmazonS3ClientBuilder.standard().build();
    private final String s3BucketName = "your-s3-bucket-name";

    @PostMapping("/process")
    public String processImages(@RequestBody String[] imageUrls) {
        CompletableFuture<?>[] futures = new CompletableFuture[imageUrls.length];

        for (int i = 0; i < imageUrls.length; i++) {
            String imageUrl = imageUrls[i];
            futures[i] = CompletableFuture.runAsync(() -> {
                try {
                    BufferedImage image = downloadImage(imageUrl);
                    BufferedImage resizedImage = resizeImage(image, 800, 600);
                    uploadImageToS3(resizedImage, imageUrl);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            });
        }

        CompletableFuture.allOf(futures).join();
        return "Images processed successfully";
    }

    private BufferedImage downloadImage(String imageUrl) throws IOException {
        URL url = new URL(imageUrl);
        return ImageIO.read(url);
    }

    private BufferedImage resizeImage(BufferedImage image, int width, int height) throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        Thumbnails.of(image)
                .size(width, height)
                .toOutputStream(os);
        byte[] bytes = os.toByteArray();
        InputStream is = new ByteArrayInputStream(bytes);
        return ImageIO.read(is);
    }

    private void uploadImageToS3(BufferedImage image, String imageUrl) throws IOException {
        ByteArrayOutputStream os = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", os);
        InputStream is = new ByteArrayInputStream(os.toByteArray());

        String key = "resized_" + imageUrl.substring(imageUrl.lastIndexOf('/') + 1);
        s3Client.putObject(new PutObjectRequest(s3BucketName, key, is, null));
    }
}