import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class FileDownloaderService {
    private static final String DIRECTORY_ROOT = "downloads";
    private static final int MAX_THREADS = 5;

    private final ExecutorService executor;

    public FileDownloaderService() {
        executor = Executors.newFixedThreadPool(MAX_THREADS);
    }

    public void downloadFile(String url) {
        Callable<Void> task = () -> {
            try {
                downloadFile(url, getFileType(url));
            } catch (IOException e) {
                System.out.println("Error downloading file: " + e.getMessage());
            }
            return null;
        };
        executor.submit(task);
    }

    private void downloadFile(String url, String fileType) throws IOException {
        URL fileUrl = new URL(url);
        try (InputStream inputStream = fileUrl.openStream();
             FileOutputStream outputStream = new FileOutputStream(getFilePath(fileType, url))) {
            byte[] buffer = new byte[1024];
            int bytesRead;
            while ((bytesRead = inputStream.read(buffer)) != -1) {
                outputStream.write(buffer, 0, bytesRead);
            }
        }
    }

    private String getFileType(String url) {
        String[] parts = url.split("\\.");
        return parts[parts.length - 1];
    }

    private String getFilePath(String fileType, String url) {
        String directoryPath = DIRECTORY_ROOT + File.separator + fileType;
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
        String fileName = url.substring(url.lastIndexOf('/') + 1);
        return directoryPath + File.separator + fileName;
    }

    public void shutDown() {
        executor.shutdown();
    }
}
import java.util.concurrent.ExecutionException;
import java.util.concurrent.Future;

public class FileDownloaderExample {
    public static void main(String[] args) throws ExecutionException, InterruptedException {
        FileDownloaderService fileDownloaderService = new FileDownloaderService();

        String[] urls = {
                "https://example.com/file1.pdf",
                "https://example.com/file2.jpg",
                "https://example.com/file3.txt"
        };

        for (String url : urls) {
            fileDownloaderService.downloadFile(url);
        }

        fileDownloaderService.shutDown();
    }
}
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class FileDownloaderInitializer {
    public static void init() {
        ExecutorService executor = Executors.newFixedThreadPool(5);
        // ...
    }
}
import java.io.File;
import java.io.IOException;

public class DirectoryCreator {
    public static void createDirectory(String directoryPath) throws IOException {
        File directory = new File(directoryPath);
        if (!directory.exists()) {
            directory.mkdirs();
        }
    }
}