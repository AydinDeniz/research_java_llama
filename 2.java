import java.util.*;

class Node {
    String id;
    List<Edge> edges;

    public Node(String id) {
        this.id = id;
        this.edges = new ArrayList<>();
    }

    public void addEdge(Edge edge) {
        this.edges.add(edge);
    }
}

class Edge {
    Node source;
    Node destination;
    double weight;

    public Edge(Node source, Node destination, double weight) {
        this.source = source;
        this.destination = destination;
        this.weight = weight;
    }
}

class Graph {
    List<Node> nodes;

    public Graph() {
        this.nodes = new ArrayList<>();
    }

    public void addNode(Node node) {
        this.nodes.add(node);
    }

    public void addEdge(Node source, Node destination, double weight) {
        Edge edge = new Edge(source, destination, weight);
        source.addEdge(edge);
    }

    public void printGraph() {
        for (Node node : this.nodes) {
            System.out.print(node.id + " -> ");
            for (Edge edge : node.edges) {
                System.out.print(edge.destination.id + " (" + edge.weight + ") ");
            }
            System.out.println();
        }
    }

    public List<Node> dfs(Node startNode) {
        Set<Node> visited = new HashSet<>();
        List<Node> traversalOrder = new ArrayList<>();
        dfsHelper(startNode, visited, traversalOrder);
        return traversalOrder;
    }

    private void dfsHelper(Node node, Set<Node> visited, List<Node> traversalOrder) {
        visited.add(node);
        traversalOrder.add(node);
        for (Edge edge : node.edges) {
            if (!visited.contains(edge.destination)) {
                dfsHelper(edge.destination, visited, traversalOrder);
            }
        }
    }

    public List<Node> bfs(Node startNode) {
        Set<Node> visited = new HashSet<>();
        List<Node> traversalOrder = new ArrayList<>();
        Queue<Node> queue = new LinkedList<>();
        queue.add(startNode);
        visited.add(startNode);
        while (!queue.isEmpty()) {
            Node node = queue.poll();
            traversalOrder.add(node);
            for (Edge edge : node.edges) {
                if (!visited.contains(edge.destination)) {
                    queue.add(edge.destination);
                    visited.add(edge.destination);
                }
            }
        }
        return traversalOrder;
    }

    public Map<Node, Double> dijkstra(Node startNode) {
        Map<Node, Double> distances = new HashMap<>();
        for (Node node : this.nodes) {
            distances.put(node, Double.POSITIVE_INFINITY);
        }
        distances.put(startNode, 0.0);
        PriorityQueue<Node> queue = new PriorityQueue<>((a, b) -> distances.get(a).compareTo(distances.get(b)));
        queue.add(startNode);
        while (!queue.isEmpty()) {
            Node node = queue.poll();
            for (Edge edge : node.edges) {
                double newDistance = distances.get(node) + edge.weight;
                if (newDistance < distances.get(edge.destination)) {
                    distances.put(edge.destination, newDistance);
                    queue.add(edge.destination);
                }
            }
        }
        return distances;
    }

    public double centrality(Node node) {
        Map<Node, Double> distances = dijkstra(node);
        double sum = 0.0;
        for (double distance : distances.values()) {
            sum += distance;
        }
        return sum / (this.nodes.size() - 1);
    }

    public double clusteringCoefficient(Node node) {
        int numNeighbors = node.edges.size();
        if (numNeighbors < 2) {
            return 0.0;
        }
        int numEdgesBetweenNeighbors = 0;
        for (Edge edge1 : node.edges) {
            for (Edge edge2 : node.edges) {
                if (edge1.destination == edge2.destination) {
                    continue;
                }
                for (Edge edge : edge1.destination.edges) {
                    if (edge.destination == edge2.destination) {
                        numEdgesBetweenNeighbors++;
                        break;
                    }
                }
            }
        }
        return (double) numEdgesBetweenNeighbors / (numNeighbors * (numNeighbors - 1));
    }
}

public class Main {
    public static void main(String[] args) {
        Graph graph = new Graph();
        Node nodeA = new Node("A");
        Node nodeB = new Node("B");
        Node nodeC = new Node("C");
        Node nodeD = new Node("D");
        graph.addNode(nodeA);
        graph.addNode(nodeB);
        graph.addNode(nodeC);
        graph.addNode(nodeD);
        graph.addEdge(nodeA, nodeB, 1.0);
        graph.addEdge(nodeA, nodeC, 2.0);
        graph.addEdge(nodeB, nodeD, 3.0);
        graph.addEdge(nodeC, nodeD, 1.0);
        graph.printGraph();
        System.out.println("DFS Traversal: " + graph.dfs(nodeA));
        System.out.println("BFS Traversal: " + graph.bfs(nodeA));
        System.out.println("Dijkstra's Distances: " + graph.dijkstra(nodeA));
        System.out.println("Centrality of Node A: " + graph.centrality(nodeA));
        System.out.println("Clustering Coefficient of Node A: " + graph.clusteringCoefficient(nodeA));
    }
}