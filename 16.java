import java.io.*;
import java.net.*;
import java.util.*;
import java.util.concurrent.*;

// Game server class
class GameServer {
    private ServerSocket serverSocket;
    private List<Client> clients;
    private ExecutorService executor;

    public GameServer(int port) throws IOException {
        this.serverSocket = new ServerSocket(port);
        this.clients = new ArrayList<>();
        this.executor = Executors.newCachedThreadPool();
    }

    public void start() {
        System.out.println("Game server started. Listening for incoming connections...");
        while (true) {
            try {
                Socket clientSocket = serverSocket.accept();
                Client client = new Client(clientSocket);
                clients.add(client);
                executor.execute(client);
            } catch (IOException e) {
                System.out.println("Error accepting client connection: " + e.getMessage());
            }
        }
    }

    public void broadcast(String message) {
        for (Client client : clients) {
            client.send(message);
        }
    }

    public void removeClient(Client client) {
        clients.remove(client);
    }
}

// Client class
class Client implements Runnable {
    private Socket clientSocket;
    private BufferedReader reader;
    private PrintWriter writer;

    public Client(Socket clientSocket) {
        this.clientSocket = clientSocket;
        try {
            this.reader = new BufferedReader(new InputStreamReader(clientSocket.getInputStream()));
            this.writer = new PrintWriter(clientSocket.getOutputStream(), true);
        } catch (IOException e) {
            System.out.println("Error initializing client: " + e.getMessage());
        }
    }

    public void run() {
        try {
            String message;
            while ((message = reader.readLine()) != null) {
                System.out.println("Received message from client: " + message);
                // Process the message
                if (message.startsWith("move")) {
                    // Update player position
                    String[] parts = message.split(",");
                    int x = Integer.parseInt(parts[1]);
                    int y = Integer.parseInt(parts[2]);
                    // Update player position in the game state
                    System.out.println("Updated player position: (" + x + ", " + y + ")");
                } else if (message.startsWith("fire")) {
                    // Handle player fire event
                    System.out.println("Player fired");
                }
            }
        } catch (IOException e) {
            System.out.println("Error reading from client: " + e.getMessage());
        } finally {
            try {
                clientSocket.close();
            } catch (IOException e) {
                System.out.println("Error closing client socket: " + e.getMessage());
            }
        }
    }

    public void send(String message) {
        writer.println(message);
    }
}

// Player class
class Player {
    private int x;
    private int y;
    private boolean firing;

    public Player(int x, int y) {
        this.x = x;
        this.y = y;
        this.firing = false;
    }

    public void move(int newX, int newY) {
        x = newX;
        y = newY;
    }

    public void fire() {
        firing = true;
    }

    public int getX() {
        return x;
    }

    public int getY() {
        return y;
    }

    public boolean isFiring() {
        return firing;
    }
}

// Game state class
class GameState {
    private List<Player> players;

    public GameState() {
        this.players = new ArrayList<>();
    }

    public void addPlayer(Player player) {
        players.add(player);
    }

    public void removePlayer(Player player) {
        players.remove(player);
    }

    public List<Player> getPlayers() {
        return players;
    }
}

public class Main {
    public static void main(String[] args) throws IOException {
        GameServer gameServer = new GameServer(8080);
        gameServer.start();
    }
}