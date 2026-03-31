import java.util.*;

// Node class
class Node {
    private String id;
    private String value;
    private Node leader;
    private Map<String, Node> neighbors;
    private Timer timer;

    public Node(String id) {
        this.id = id;
        this.value = null;
        this.leader = null;
        this.neighbors = new HashMap<>();
        this.timer = new Timer();
    }

    public void setValue(String value) {
        this.value = value;
    }

    public String getValue() {
        return value;
    }

    public void setLeader(Node leader) {
        this.leader = leader;
    }

    public Node getLeader() {
        return leader;
    }

    public void addNeighbor(Node neighbor) {
        neighbors.put(neighbor.getId(), neighbor);
    }

    public void removeNeighbor(Node neighbor) {
        neighbors.remove(neighbor.getId());
    }

    public void startElection() {
        // Send election messages to all neighbors
        for (Node neighbor : neighbors.values()) {
            neighbor.receiveElectionMessage(this);
        }
    }

    public void receiveElectionMessage(Node sender) {
        // If this node is not the leader, forward the election message
        if (leader == null) {
            for (Node neighbor : neighbors.values()) {
                if (neighbor != sender) {
                    neighbor.receiveElectionMessage(sender);
                }
            }
        }
    }

    public void receiveVoteMessage(Node sender) {
        // If this node receives a vote message, it becomes the leader
        if (leader == null) {
            leader = this;
            // Send leader message to all neighbors
            for (Node neighbor : neighbors.values()) {
                neighbor.receiveLeaderMessage(this);
            }
        }
    }

    public void receiveLeaderMessage(Node leader) {
        // Set the leader of this node
        this.leader = leader;
    }

    public void startTimer() {
        // Start a timer to periodically check for leader failure
        timer.scheduleAtFixedRate(new TimerTask() {
            public void run() {
                if (leader == null) {
                    startElection();
                }
            }
        }, 1000, 1000);
    }

    public String getId() {
        return id;
    }
}

// Distributed consensus algorithm class
class DistributedConsensusAlgorithm {
    private List<Node> nodes;

    public DistributedConsensusAlgorithm(List<Node> nodes) {
        this.nodes = nodes;
    }

    public void start() {
        // Start the algorithm by selecting a random node as the leader
        Node leader = nodes.get(new Random().nextInt(nodes.size()));
        leader.setLeader(leader);
        // Start the timer for each node
        for (Node node : nodes) {
            node.startTimer();
        }
    }

    public String getAgreedValue() {
        // Get the agreed value from the leader node
        Node leader = nodes.get(0).getLeader();
        return leader.getValue();
    }
}

public class Main {
    public static void main(String[] args) {
        // Create nodes
        Node node1 = new Node("node1");
        Node node2 = new Node("node2");
        Node node3 = new Node("node3");

        // Add neighbors
        node1.addNeighbor(node2);
        node1.addNeighbor(node3);
        node2.addNeighbor(node1);
        node2.addNeighbor(node3);
        node3.addNeighbor(node1);
        node3.addNeighbor(node2);

        // Create distributed consensus algorithm
        List<Node> nodes = Arrays.asList(node1, node2, node3);
        DistributedConsensusAlgorithm algorithm = new DistributedConsensusAlgorithm(nodes);

        // Start the algorithm
        algorithm.start();

        // Simulate node failure
        node2.removeNeighbor(node3);

        // Get the agreed value
        String agreedValue = algorithm.getAgreedValue();
        System.out.println("Agreed value: " + agreedValue);
    }
}