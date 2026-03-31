import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ImageFilter {

    public static BufferedImage toGrayscale(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage grayImage = new BufferedImage(width, height, BufferedImage.TYPE_BYTE_GRAY);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int rgb = image.getRGB(x, y);
                Color color = new Color(rgb);
                int gray = (int) (color.getRed() * 0.299 + color.getGreen() * 0.587 + color.getBlue() * 0.114);
                grayImage.setRGB(x, y, new Color(gray, gray, gray).getRGB());
            }
        }
        return grayImage;
    }

    public static BufferedImage blur(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage blurredImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 1; y < height - 1; y++) {
            for (int x = 1; x < width - 1; x++) {
                int sumRed = 0, sumGreen = 0, sumBlue = 0;
                for (int ky = -1; ky <= 1; ky++) {
                    for (int kx = -1; kx <= 1; kx++) {
                        Color color = new Color(image.getRGB(x + kx, y + ky));
                        sumRed += color.getRed();
                        sumGreen += color.getGreen();
                        sumBlue += color.getBlue();
                    }
                }
                int avgRed = sumRed / 9;
                int avgGreen = sumGreen / 9;
                int avgBlue = sumBlue / 9;
                blurredImage.setRGB(x, y, new Color(avgRed, avgGreen, avgBlue).getRGB());
            }
        }
        return blurredImage;
    }

    public static void main(String[] args) {
        try {
            BufferedImage image = ImageIO.read(new File("input.jpg"));
            BufferedImage grayImage = toGrayscale(image);
            BufferedImage blurredImage = blur(image);

            ImageIO.write(grayImage, "jpg", new File("gray_output.jpg"));
            ImageIO.write(blurredImage, "jpg", new File("blur_output.jpg"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class ImageTransform {

    public static BufferedImage rotate(BufferedImage image, double angle) {
        double rads = Math.toRadians(angle);
        double sin = Math.abs(Math.sin(rads));
        double cos = Math.abs(Math.cos(rads));
        int w = image.getWidth();
        int h = image.getHeight();
        int newWidth = (int) Math.floor(w * cos + h * sin);
        int newHeight = (int) Math.floor(h * cos + w * sin);

        BufferedImage rotatedImage = new BufferedImage(newWidth, newHeight, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = rotatedImage.createGraphics();
        AffineTransform at = new AffineTransform();
        at.translate((newWidth - w) / 2, (newHeight - h) / 2);
        at.rotate(rads, w / 2, h / 2);
        g2d.setTransform(at);
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();

        return rotatedImage;
    }

    public static BufferedImage scale(BufferedImage image, double scaleFactor) {
        int w = (int) (image.getWidth() * scaleFactor);
        int h = (int) (image.getHeight() * scaleFactor);
        BufferedImage scaledImage = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2d = scaledImage.createGraphics();
        AffineTransform at = new AffineTransform();
        at.scale(scaleFactor, scaleFactor);
        g2d.setTransform(at);
        g2d.drawImage(image, 0, 0, null);
        g2d.dispose();

        return scaledImage;
    }

    public static BufferedImage crop(BufferedImage image, int x, int y, int width, int height) {
        return image.getSubimage(x, y, width, height);
    }

    public static void main(String[] args) {
        try {
            BufferedImage image = ImageIO.read(new File("input.jpg"));
            BufferedImage rotatedImage = rotate(image, 45);
            BufferedImage scaledImage = scale(image, 0.5);
            BufferedImage croppedImage = crop(image, 50, 50, 200, 200);

            ImageIO.write(rotatedImage, "jpg", new File("rotated_output.jpg"));
            ImageIO.write(scaledImage, "jpg", new File("scaled_output.jpg"));
            ImageIO.write(croppedImage, "jpg", new File("cropped_output.jpg"));
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
import org.deeplearning4j.nn.multilayer.MultiLayerNetwork;
import org.deeplearning4j.util.ModelSerializer;
import org.nd4j.linalg.api.ndarray.INDArray;
import org.nd4j.linalg.dataset.api.preprocessor.ImagePreProcessingScaler;
import org.nd4j.linalg.factory.Nd4j;
import org.nd4j.linalg.io.ClassPathResource;

import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageClassifier {

    private MultiLayerNetwork model;
    private ImagePreProcessingScaler scaler;

    public ImageClassifier(String modelPath) throws IOException {
        this.model = ModelSerializer.restoreMultiLayerNetwork(new File(modelPath));
        this.scaler = new ImagePreProcessingScaler(0, 1);
    }

    public String classify(BufferedImage image) {
        INDArray input = scaler.transform(image);
        INDArray output = model.output(input);
        int predictedClass = Nd4j.argMax(output, 1).getInt(0);
        return "Class " + predictedClass;
    }

    public static void main(String[] args) {
        try {
            ImageClassifier classifier = new ImageClassifier("path/to/model.zip");
            BufferedImage image = ImageIO.read(new File("input.jpg"));
            String result = classifier.classify(image);
            System.out.println("Classification result: " + result);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}