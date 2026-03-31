// 86_DistributedCounter.java

import java.io.*;
import java.net.*;
import java.util.concurrent.*;

public class DistributedCounter {
    private final ServerSocket serverSocket;
    private final ConcurrentHashMap<String, Integer> counters;
    private final ExecutorService executor;

    public DistributedCounter(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
        this.counters = new ConcurrentHashMap<>();
        this.executor = Executors.newCachedThreadPool();
    }

    public void start() {
        executor.submit(this::acceptConnections);
    }

    private void acceptConnections() {
        while (!serverSocket.isClosed()) {
            try {
                Socket socket = serverSocket.accept();
                executor.submit(() -> handleConnection(socket));
            } catch (IOException e) {
                System.out.println("Error accepting connection");
            }
        }
    }

    private void handleConnection(Socket socket) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

            String command = reader.readLine();
            String[] parts = command.split(" ");
            String counterName = parts[1];

            if (parts[0].equals("INCREMENT")) {
                int value = counters.getOrDefault(counterName, 0) + 1;
                counters.put(counterName, value);
                writer.println("OK");
            } else if (parts[0].equals("READ")) {
                int value = counters.getOrDefault(counterName, 0);
                writer.println(value);
            } else {
                writer.println("ERROR");
            }
        } catch (IOException e) {
            System.out.println("Error handling connection");
        }
    }

    public static void main(String[] args) throws IOException {
        DistributedCounter counter = new DistributedCounter(8080);
        counter.start();
    }

    public static class Client {
        public static void main(String[] args) throws UnknownHostException, IOException {
            Socket socket = new Socket("localhost", 8080);
            try (PrintWriter writer = new PrintWriter(socket.getOutputStream(), true);
                 BufferedReader reader = new BufferedReader(new InputStreamReader(socket.getInputStream()))) {

                writer.println("INCREMENT myCounter");
                System.out.println(reader.readLine());

                writer.println("READ myCounter");
                System.out.println(reader.readLine());
            }
        }
    }
}