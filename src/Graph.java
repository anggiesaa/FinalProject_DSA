import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

public class Graph {
    public static class Edge {
        public int to;
        public double distance;
        public int time;
        public String roadName;

        public Edge(int to, double distance, int time, String roadName) {
            this.to = to;
            this.distance = distance;
            this.time = time;
            this.roadName = roadName;
        }
    }

    public static class DijkstraResult {
        public static final int MAX_VALUE = 1_000_000_000;

        public int[] distance;
        public int[] previous;

        public DijkstraResult(int[] distance, int[] previous) {
            this.distance = distance;
            this.previous = previous;
        }

        public List<Integer> pathTo(int destination) {
            List<Integer> path = new ArrayList<Integer>();

            if(distance[destination] == MAX_VALUE) return path;

            int current = destination;
            while(current != -1) {
                path.add(current);
                current = previous[current];
            }

            int left = 0;
            int right = path.size() - 1;
            
            while(left < right) {
                int temp = path.get(left);
                path.set(left, path.get(right));
                path.set(right, temp);
                left++;
                right--;
            }

            return path;
        }
    }

    private List<Node> nodes = new ArrayList<Node>();
    private Map<String, Integer> nodeIndex = new HashMap<String, Integer>();
    private List<List<Edge>> adjacency = new ArrayList<List<Edge>>();
    private int arcCount = 0;

    public void loadNodes() {
        Scanner sc = new Scanner(Main.class.getResourceAsStream("nodes_graph_surabaya_barat.txt"));

        if(sc.hasNextLine()) sc.nextLine();

        int lineNo = 1;

        while(sc.hasNextLine()) {
            lineNo++;
            String line = sc.nextLine().trim();

            if(line.length() == 0) continue;
            String[] data = line.split(",", 5);

            Node node = new Node(data[0].trim(), data[1].trim(), data[2].trim());

            nodeIndex.put(node.id, nodes.size());

            nodes.add(node);

            adjacency.add(new ArrayList<Edge>());
        }

        sc.close();
    }

    public void loadEdges() {
        Scanner sc = new Scanner(Main.class.getResourceAsStream("edges_graph_surabaya_barat.txt"));

        if(sc.hasNextLine()) sc.nextLine();

        int lineNo = 1;

        while(sc.hasNextLine()) {
            lineNo++;
            String line = sc.nextLine().trim();

            if(line.length() == 0) continue;

            String[] data = line.split(",", 6);

            Integer from = nodeIndex.get(data[0].trim());
            Integer to = nodeIndex.get(data[1].trim());
            if(from == null || to == null) continue;

            double distance = Double.parseDouble(data[3].trim());

            int time = Integer.parseInt(data[4].trim());

            adjacency.get(from).add(new Edge(to, distance, time, data[2].trim()));
            arcCount++;
        }

        sc.close();
    }

    public int size() {
        return nodes.size();
    }

    public int arcCount() {
        return arcCount;
    }

    public Node getNode(int index) {
        return nodes.get(index);
    }

    public List<Node> getNodes() {
        return nodes;
    }

    public int indexOf(String id) {
        Integer index = nodeIndex.get(id);
        return index == null ? -1 : index;
    }

    public boolean[] bfs(int start) {
        boolean[] visited = new boolean[nodes.size()];

        ArrayList<Integer> queue = new ArrayList<Integer>();

        int front = 0;
        
        visited[start] = true;

        queue.add(start);

        while(front < queue.size()) {
            int current = queue.get(front++);

            for (Edge edge : adjacency.get(current)) {
                if(!visited[edge.to]) {
                    visited[edge.to] = true;
                    queue.add(edge.to);
                }
            }
        }

        return visited;
    }

    public DijkstraResult dijkstra(int start) {
        int n = nodes.size();
        int[] distance = new int[n];
        int[] previous = new int[n];
        boolean[] visited = new boolean[n];

        for(int i = 0; i < n; i++) {
            distance[i] = DijkstraResult.MAX_VALUE;
            previous[i] = -1;
            visited[i] = false;
        }

        distance[start] = 0;

        for(int count = 0; count < n; count++) {
            int current = -1;
            int minDistance = DijkstraResult.MAX_VALUE;

            for(int i = 0; i < n; i++) {
                if(!visited[i] && distance[i] < minDistance) {
                    minDistance = distance[i];
                    current = i;
                }
            }

            if(current == - 1) break;
            visited[current] = true;

            for(Edge edge : adjacency.get(current)) {
                if(!visited[edge.to] && distance[current] + edge.time < distance[edge.to]) {
                    distance[edge.to] = distance[current] + edge.time;
                    previous[edge.to] = current;
                }
            }
        }

        return new DijkstraResult(distance, previous);
    }
}