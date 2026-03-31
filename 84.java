// 84_ImageFilter.java

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;

public class ImageFilter {
    public static void main(String[] args) throws IOException {
        BufferedImage image = ImageIO.read(new File("input.jpg"));

        // Apply filters
        image = applyBlur(image);
        image = applySharpen(image);
        image = applyGrayscale(image);

        // Save result
        ImageIO.write(image, "jpg", new File("output.jpg"));
    }

    public static BufferedImage applyBlur(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage blurredImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int red = 0, green = 0, blue = 0;
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        int pixelX = x + i;
                        int pixelY = y + j;
                        if (pixelX >= 0 && pixelX < width && pixelY >= 0 && pixelY < height) {
                            int pixel = image.getRGB(pixelX, pixelY);
                            red += (pixel >> 16) & 0xFF;
                            green += (pixel >> 8) & 0xFF;
                            blue += pixel & 0xFF;
                        }
                    }
                }
                red /= 9;
                green /= 9;
                blue /= 9;
                int pixel = (red << 16) | (green << 8) | blue;
                blurredImage.setRGB(x, y, pixel);
            }
        }
        return blurredImage;
    }

    public static BufferedImage applySharpen(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage sharpenedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int red = 0, green = 0, blue = 0;
                for (int i = -1; i <= 1; i++) {
                    for (int j = -1; j <= 1; j++) {
                        int pixelX = x + i;
                        int pixelY = y + j;
                        if (pixelX >= 0 && pixelX < width && pixelY >= 0 && pixelY < height) {
                            int pixel = image.getRGB(pixelX, pixelY);
                            red += (pixel >> 16) & 0xFF;
                            green += (pixel >> 8) & 0xFF;
                            blue += pixel & 0xFF;
                        }
                    }
                }
                red = Math.min(255, Math.max(0, red - (red / 9)));
                green = Math.min(255, Math.max(0, green - (green / 9)));
                blue = Math.min(255, Math.max(0, blue - (blue / 9)));
                int pixel = (red << 16) | (green << 8) | blue;
                sharpenedImage.setRGB(x, y, pixel);
            }
        }
        return sharpenedImage;
    }

    public static BufferedImage applyGrayscale(BufferedImage image) {
        int width = image.getWidth();
        int height = image.getHeight();
        BufferedImage grayscaleImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);

        for (int y = 0; y < height; y++) {
            for (int x = 0; x < width; x++) {
                int pixel = image.getRGB(x, y);
                int red = (pixel >> 16) & 0xFF;
                int green = (pixel >> 8) & 0xFF;
                int blue = pixel & 0xFF;
                int gray = (int) (0.2126 * red + 0.7152 * green + 0.0722 * blue);
                pixel = (gray << 16) | (gray << 8) | gray;
                grayscaleImage.setRGB(x, y, pixel);
            }
        }
        return grayscaleImage;
    }
}