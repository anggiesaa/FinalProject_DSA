import java.util.ArrayList;
import java.util.List;

public class DispatchService {

    // Hasil satu kali proses pengiriman unit, untuk ditampilkan oleh UI. 
    public static class DispatchResult {

        public enum Status { NO_REPORT, NO_STATION_REACHABLE, ALL_UNITS_BUSY, UNIT_NOT_FOUND, DISPATCHED }

        public final Status status;
        public final FireReport report;
        public final FireUnit unit;
        public final Node station;
        public final int minutes;
        public final List<Node> route; // dari pos menuju lokasi kejadian

        public DispatchResult(Status status, FireReport report) {
            this(status, report, null, null, 0, null);
        }

        public DispatchResult(Status status, FireReport report, FireUnit unit,
                              Node station, int minutes, List<Node> route) {
            this.status = status;
            this.report = report;
            this.unit = unit;
            this.station = station;
            this.minutes = minutes;
            this.route = route;
        }
    }

    // Empat pos pemadam sesuai data lokasi.
    public static final String[] STATION_IDS = {"P01", "P02", "P03", "P04"};

    private final Graph graph;
    private final ReportQueue queue;
    private final UnitManager units;

    public DispatchService(Graph graph, ReportQueue queue, UnitManager units) {
        this.graph = graph;
        this.queue = queue;
        this.units = units;
    }

    public DispatchResult dispatchNext() {
        if (queue.isEmpty()) {
            return new DispatchResult(DispatchResult.Status.NO_REPORT, null);
        }

        // Merge Sort memastikan seluruh antrean berada dalam urutan prioritas.
        queue.sortAll();
        FireReport report = queue.peek();
        int incidentIndex = graph.indexOf(report.locationId);

        // BFS mengecek apakah pos dapat dijangkau dari lokasi kejadian.
        boolean[] reachable = graph.bfs(incidentIndex);
        boolean anyReachableStation = false;
        for (String stationId : STATION_IDS) {
            if (reachable[graph.indexOf(stationId)]) anyReachableStation = true;
        }
        if (!anyReachableStation) {
            queue.poll();
            return new DispatchResult(DispatchResult.Status.NO_STATION_REACHABLE, report);
        }

        // Dijkstra mencari waktu minimum dari lokasi kejadian ke semua pos.
        Graph.DijkstraResult result = graph.dijkstra(incidentIndex);
        FireUnit candidate = null;
        int selectedStationIndex = -1;
        int bestTime = Graph.DijkstraResult.MAX_VALUE;

        for (String stationId : STATION_IDS) {
            int stationIndex = graph.indexOf(stationId);
            if (!reachable[stationIndex]) continue;
            if (result.distance[stationIndex] == Graph.DijkstraResult.MAX_VALUE) continue;

            FireUnit available = units.findAvailableAtStation(stationId);
            if (available != null && result.distance[stationIndex] < bestTime) {
                bestTime = result.distance[stationIndex];
                candidate = available;
                selectedStationIndex = stationIndex;
            }
        }

        if (candidate == null) {
            return new DispatchResult(DispatchResult.Status.ALL_UNITS_BUSY, report);
        }

        // Binary Search dipakai untuk mencari unit berdasarkan ID.
        FireUnit unit = units.find(candidate.id);
        if (unit == null) {
            return new DispatchResult(DispatchResult.Status.UNIT_NOT_FOUND, report);
        }
        unit.available = false;

        // Jalur Dijkstra dihitung dari lokasi kejadian; dibalik agar tampil pos -> lokasi.
        List<Integer> path = result.pathTo(selectedStationIndex);
        List<Node> route = new ArrayList<Node>();
        for (int i = path.size() - 1; i >= 0; i--) route.add(graph.getNode(path.get(i)));

        queue.poll();
        return new DispatchResult(DispatchResult.Status.DISPATCHED, report, unit,
                graph.getNode(selectedStationIndex), bestTime, route);
    }
}
