import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.net.URL;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import javax.imageio.ImageIO;
import javax.ws.rs.Consumes;
import javax.ws.rs.POST;
import javax.ws.rs.Path;
import javax.ws.rs.Produces;
import javax.ws.rs.core.MediaType;
import javax.ws.rs.core.Response;

import com.google.cloud.storage.BlobId;
import com.google.cloud.storage.BlobInfo;
import com.google.cloud.storage.Storage;
import com.google.cloud.storage.StorageOptions;

@Path("/images")
public class ImageProcessor {

    private static final int WIDTH = 800;
    private static final int HEIGHT = 600;
    private static final String BUCKET_NAME = "image-bucket";
    private static final ExecutorService executor = Executors.newFixedThreadPool(10);

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    public Response processImages(ImageRequest request) {
        CompletableFuture<Void> future = CompletableFuture.runAsync(() -> processImage(request.getUrl()), executor);
        return Response.accepted().build();
    }

    private void processImage(String url) {
        try {
            BufferedImage image = downloadImage(url);
            BufferedImage resizedImage = resizeImage(image);
            uploadImage(resizedImage, url);
        } catch (IOException e) {
            System.out.println("Error processing image: " + e.getMessage());
        }
    }

    private BufferedImage downloadImage(String url) throws IOException {
        URL imageUrl = new URL(url);
        return ImageIO.read(imageUrl);
    }

    private BufferedImage resizeImage(BufferedImage image) {
        BufferedImage resizedImage = new BufferedImage(WIDTH, HEIGHT, BufferedImage.TYPE_INT_RGB);
        resizedImage.getGraphics().drawImage(image, 0, 0, WIDTH, HEIGHT, null);
        return resizedImage;
    }

    private void uploadImage(BufferedImage image, String url) throws IOException {
        Storage storage = StorageOptions.getDefaultInstance().getService();
        String filename = url.substring(url.lastIndexOf('/') + 1);
        BlobId blobId = BlobId.of(BUCKET_NAME, filename);
        BlobInfo blobInfo = BlobInfo.newBuilder(blobId).setContentType("image/jpeg").build();
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        ImageIO.write(image, "jpg", bos);
        storage.create(blobInfo, bos.toByteArray());
    }

    public static class ImageRequest {
        private String url;

        public String getUrl() {
            return url;
        }

        public void setUrl(String url) {
            this.url = url;
        }
    }
}