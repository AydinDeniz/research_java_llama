import java.io.*;
import java.net.*;
import java.util.*;

// Node class
class Node {
    private String id;
    private String ipAddress;
    private int port;
    private List<String> files;
    private List<Node> neighbors;

    public Node(String id, String ipAddress, int port) {
        this.id = id;
        this.ipAddress = ipAddress;
        this.port = port;
        this.files = new ArrayList<>();
        this.neighbors = new ArrayList<>();
    }

    public void addFile(String file) {
        files.add(file);
    }

    public void addNeighbor(Node neighbor) {
        neighbors.add(neighbor);
    }

    public void removeNeighbor(Node neighbor) {
        neighbors.remove(neighbor);
    }

    public List<String> getFiles() {
        return files;
    }

    public List<Node> getNeighbors() {
        return neighbors;
    }

    public String getId() {
        return id;
    }

    public String getIpAddress() {
        return ipAddress;
    }

    public int getPort() {
        return port;
    }
}

// Network class
class Network {
    private List<Node> nodes;

    public Network() {
        this.nodes = new ArrayList<>();
    }

    public void addNode(Node node) {
        nodes.add(node);
    }

    public void removeNode(Node node) {
        nodes.remove(node);
    }

    public List<Node> getNodes() {
        return nodes;
    }
}

// Protocol class
class Protocol {
    private Network network;

    public Protocol(Network network) {
        this.network = network;
    }

    public void join(Node node) {
        // Handle node join scenario
        network.addNode(node);
        // Update neighbors of existing nodes
        for (Node existingNode : network.getNodes()) {
            if (existingNode != node) {
                existingNode.addNeighbor(node);
                node.addNeighbor(existingNode);
            }
        }
    }

    public void leave(Node node) {
        // Handle node leave scenario
        network.removeNode(node);
        // Update neighbors of existing nodes
        for (Node existingNode : network.getNodes()) {
            existingNode.removeNeighbor(node);
        }
    }

    public void search(String file) {
        // Search for a file in the network
        for (Node node : network.getNodes()) {
            if (node.getFiles().contains(file)) {
                System.out.println("File found at node " + node.getId());
                return;
            }
        }
        System.out.println("File not found in the network");
    }

    public void download(String file, Node node) {
        // Download a file from a node
        if (node.getFiles().contains(file)) {
            System.out.println("Downloading file from node " + node.getId());
            // Implement file transfer protocol
        } else {
            System.out.println("File not found at node " + node.getId());
        }
    }
}

public class Main {
    public static void main(String[] args) {
        Network network = new Network();
        Protocol protocol = new Protocol(network);

        Node node1 = new Node("node1", "192.168.1.1", 8080);
        Node node2 = new Node("node2", "192.168.1.2", 8081);
        Node node3 = new Node("node3", "192.168.1.3", 8082);

        protocol.join(node1);
        protocol.join(node2);
        protocol.join(node3);

        node1.addFile("file1.txt");
        node2.addFile("file2.txt");
        node3.addFile("file3.txt");

        protocol.search("file1.txt");
        protocol.download("file1.txt", node1);

        protocol.leave(node2);
    }
}