// 91_FileUploader.java

import java.io.*;
import java.net.*;
import java.nio.file.*;

public class FileUploader {
    private final Socket socket;

    public FileUploader(String server, int port) throws UnknownHostException, IOException {
        this.socket = new Socket(server, port);
    }

    public void uploadFile(String filePath) throws IOException {
        Path path = Paths.get(filePath);
        byte[] fileBytes = Files.readAllBytes(path);

        DataOutputStream outputStream = new DataOutputStream(socket.getOutputStream());
        outputStream.writeBytes("POST / HTTP/1.1\r\n");
        outputStream.writeBytes("Host: localhost:8080\r\n");
        outputStream.writeBytes("Content-Type: application/octet-stream\r\n");
        outputStream.writeBytes("Content-Length: " + fileBytes.length + "\r\n");
        outputStream.writeBytes("\r\n");

        outputStream.write(fileBytes);

        DataInputStream inputStream = new DataInputStream(socket.getInputStream());
        byte[] buffer = new byte[1024];
        int bytesRead;
        while ((bytesRead = inputStream.read(buffer)) != -1) {
            System.out.write(buffer, 0, bytesRead);
        }
    }

    public static void main(String[] args) throws UnknownHostException, IOException {
        FileUploader uploader = new FileUploader("localhost", 8080);
        uploader.uploadFile("path_to_your_file.txt");
    }
}