// 85_MessageQueue.java

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class MessageQueue {
    private final BlockingQueue<String> queue;
    private final ServerSocket serverSocket;
    private final ExecutorService producerExecutor;
    private final ExecutorService consumerExecutor;

    public MessageQueue(int port) throws IOException {
        this.queue = new LinkedBlockingQueue<>();
        this.serverSocket = new ServerSocket(port);
        this.producerExecutor = Executors.newCachedThreadPool();
        this.consumerExecutor = Executors.newCachedThreadPool();
    }

    public void start() {
        producerExecutor.submit(this::acceptProducers);
        consumerExecutor.submit(this::consumeMessages);
    }

    private void acceptProducers() {
        while (!serverSocket.isClosed()) {
            try {
                Socket socket = serverSocket.accept();
                producerExecutor.submit(() -> handleProducer(socket));
            } catch (IOException e) {
                System.out.println("Error accepting producer connection");
            }
        }
    }

    private void handleProducer(Socket socket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {
            String message;
            while ((message = reader.readLine()) != null) {
                queue.put(message);
            }
        } catch (IOException | InterruptedException e) {
            System.out.println("Error handling producer connection");
        }
    }

    private void consumeMessages() {
        while (!serverSocket.isClosed()) {
            try {
                String message = queue.take();
                System.out.println("Consumed message: " + message);
            } catch (InterruptedException e) {
                System.out.println("Error consuming message");
            }
        }
    }

    public static void main(String[] args) throws IOException {
        MessageQueue messageQueue = new MessageQueue(8080);
        messageQueue.start();
    }

    public static class Producer {
        public static void main(String[] args) throws UnknownHostException, IOException {
            Socket socket = new Socket("localhost", 8080);
            try (PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {
                writer.println("Hello, world!");
            }
        }
    }
}