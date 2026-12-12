import java.util.Arrays;
import java.util.List;
import java.util.Scanner;

public class Main {

    public static void main(String[] args) {
        ConsoleUI ui = new ConsoleUI();
        Graph graph = new Graph();
    
        try {
            graph.loadNodes();
            graph.loadEdges();
        } catch (Exception e) {
            ui.header("GAGAL MEMUAT DATA GRAPH");
            ui.error(e.getMessage());
            ui.info("Pastikan kedua file TXT berada dalam folder tempat program dijalankan.");
            return;
        }

        ReportQueue queue = new ReportQueue();
        UnitManager units = new UnitManager();
        DispatchService dispatch = new DispatchService(graph, queue, units);

        new MenuController(graph, queue, units, dispatch, ui).run();
       
    }

    
    static class ConsoleUI {

        public static class InputClosedException extends RuntimeException {
            private static final long serialVersionUID = 1L;

            public InputClosedException() {
                super("Input ditutup.");
            }
        }

        private static final int WIDTH = 64;
        private final Scanner in = new Scanner(System.in);

        //  tampilan 

        private static String line(char c) {
            char[] chars = new char[WIDTH];
            Arrays.fill(chars, c);
            return new String(chars);
        }

        public void header(String title) {
            System.out.println();
            System.out.println(line('='));
            System.out.println("  " + title);
            System.out.println(line('='));
        }

        public void divider() {
            System.out.println(line('-'));
        }

        public void info(String message) {
            System.out.println("[INFO]     " + message);
        }

        public void success(String message) {
            System.out.println("[BERHASIL] " + message);
        }

        public void error(String message) {
            System.out.println("[GAGAL]    " + message);
        }

        public void field(String label, String value) {
            System.out.println(String.format("  %-16s: %s", label, value));
        }

        public void showMainMenu(int queueSize, int availableUnits, int totalUnits) {
            header("MENU UTAMA");
            System.out.println("  Antrean laporan : " + queueSize
                    + "   |   Unit tersedia : " + availableUnits + "/" + totalUnits);
            divider();
            System.out.println("  1. Tambah laporan kebakaran");
            System.out.println("  2. Lihat antrean laporan");
            System.out.println("  3. Proses laporan dan kirim unit");
            System.out.println("  4. Cari unit berdasarkan ID (Binary Search)");
            System.out.println("  5. Lihat status seluruh unit");
            System.out.println("  6. Selesaikan tugas unit (ubah menjadi tersedia)");
            System.out.println("  7. Lihat daftar lokasi/node graph");
            System.out.println("  0. Keluar");
            divider();
        }

        public void showReportTable(List<FireReport> reports) {
            System.out.println(String.format("%-3s %-10s %-8s %-10s %7s", "No", "ID", "Lokasi", "Keparahan", "Risiko"));
            divider();
            for (int i = 0; i < reports.size(); i++) {
                FireReport r = reports.get(i);
                System.out.println(String.format("%-3d %-10s %-8s %-10s %7d",
                        i + 1, r.id, r.locationId, r.severityName(), r.risk));
            }
        }

        public void showUnitTable(FireUnit[] units) {
            System.out.println(String.format("%-8s %-6s %-10s", "ID Unit", "Pos", "Status"));
            divider();
            for (FireUnit u : units) {
                System.out.println(String.format("%-8s %-6s %-10s", u.id, u.stationId, u.statusName()));
            }
        }

        public void showNodeTable(List<Node> nodes) {
            System.out.println(String.format("%-5s %-46s %-10s", "ID", "Nama lokasi", "Jenis"));
            divider();
            for (Node n : nodes) {
                System.out.println(String.format("%-5s %-46s %-10s", n.id, n.name, n.type));
            }
        }

        // input 

        public String readLine(String prompt) {
            System.out.print(prompt);
            if (!in.hasNextLine()) throw new InputClosedException();
            return in.nextLine().trim();
        }

        public int readInt(String prompt) {
            while (true) {
                String value = readLine(prompt);
                return Integer.parseInt(value);
            }
        }

        public void pause() {
            System.out.println();
            System.out.print("Tekan Enter untuk kembali ke menu...");
            if (in.hasNextLine()) in.nextLine();
        }
    }


    
    static class MenuController {

        private final Graph graph;
        private final ReportQueue queue;
        private final UnitManager units;
        private final DispatchService dispatch;
        private final ConsoleUI ui;

        public MenuController(Graph graph, ReportQueue queue, UnitManager units,
                              DispatchService dispatch, ConsoleUI ui) {
            this.graph = graph;
            this.queue = queue;
            this.units = units;
            this.dispatch = dispatch;
            this.ui = ui;
        }

        public void run() {
            showWelcome();
            int choice;
            do {
                ui.showMainMenu(queue.size(), units.availableCount(), units.count());
                choice = ui.readInt("Pilih menu [0-7]: ");

                switch (choice) {
                    case 1: addReport(); break;
                    case 2: showReports(); break;
                    case 3: processNextReport(); break;
                    case 4: searchUnit(); break;
                    case 5: showUnits(); break;
                    case 6: finishUnit(); break;
                    case 7: showNodes(); break;
                    case 0: break;
                    default: ui.error("Pilihan tidak tersedia. Masukkan angka 0 sampai 7.");
                }
                if (choice >= 1 && choice <= 7) ui.pause();
            } while (choice != 0);

            ui.header("PROGRAM SELESAI");
            ui.info("Tetap aman!");
        }

        private void showWelcome() {
            ui.header("SISTEM RESPON DARURAT PEMADAM KEBAKARAN - SURABAYA BARAT");
            ui.success("Graph dimuat: " + graph.size() + " node, " + graph.arcCount() + " ruas (dua arah).");
            ui.info("Unit awal simulasi: " + units.count() + " unit (1 unit per pos).");
        }

        //  INPUT LAPORAN 
        private void addReport() {
            ui.header("[1] TAMBAH LAPORAN KEBAKARAN");
            String id = ui.readLine("ID laporan : ");
            if (id.length() == 0) {
                ui.error("ID laporan tidak boleh kosong.");
                return;
            }
            if (queue.containsId(id)) {
                ui.error("ID laporan sudah digunakan.");
                return;
            }

            ui.info("ID lokasi contoh: K01, S03, P01. Lihat menu 7 untuk daftar lengkap.");
            String location = ui.readLine("ID lokasi  : ").toUpperCase();
            if (graph.indexOf(location) == -1) {
                ui.error("Lokasi \"" + location + "\" tidak ditemukan di dalam graph.");
                return;
            }

            ui.info("Tingkat keparahan: 1. Berat  2. Sedang  3. Ringan");
            int severity = ui.readInt("Keparahan  : ");
            if (severity < 1 || severity > 3) {
                ui.error("Tingkat keparahan harus 1, 2, atau 3.");
                return;
            }
            int risk = ui.readInt("Risiko/korban (angka): ");
            if (risk < 0) risk = 0;

            FireReport report = queue.add(id, location, severity, risk);
            System.out.println();
            ui.success("Laporan ditambahkan ke antrean.");
            ui.field("ID laporan", report.id);
            ui.field("Lokasi", report.locationId + " - " + graph.getNode(graph.indexOf(report.locationId)).name);
            ui.field("Keparahan", report.severityName());
            ui.field("Risiko", String.valueOf(report.risk));
            ui.field("Urutan laporan", String.valueOf(report.reportOrder));
        }

        private void showReports() {
            ui.header("[2] ANTREAN LAPORAN (PRIORITAS TERTINGGI DI ATAS)");
            if (queue.isEmpty()) {
                ui.info("Belum ada laporan dalam antrean.");
                return;
            }
            // Merge Sort digunakan untuk mengurutkan ulang seluruh antrean.
            queue.sortAll();
            ui.showReportTable(queue.getAll());
            ui.divider();
            ui.info("Total " + queue.size() + " laporan menunggu.");
        }

        // PROSES PENGIRIMAN UNIT
        private void processNextReport() {
            ui.header("[3] PROSES LAPORAN DAN KIRIM UNIT");
            DispatchService.DispatchResult result = dispatch.dispatchNext();
            FireReport report = result.report;

            if (result.status == DispatchService.DispatchResult.Status.NO_REPORT) {
                ui.info("Tidak ada laporan yang perlu diproses.");
                return;
            }

            ui.field("Laporan", report.id);
            ui.field("Lokasi", report.locationId + " - " + graph.getNode(graph.indexOf(report.locationId)).name);
            ui.field("Keparahan", report.severityName());
            System.out.println();

            switch (result.status) {
                case NO_STATION_REACHABLE:
                    ui.error("Tidak ada pos pemadam yang dapat dijangkau melalui graph.");
                    ui.info("Laporan dikeluarkan dari antrean.");
                    break;
                case ALL_UNITS_BUSY:
                    ui.error("Semua unit sedang bertugas. Laporan tetap berada dalam antrean.");
                    ui.info("Selesaikan tugas unit lewat menu 6, lalu proses kembali.");
                    break;
                case UNIT_NOT_FOUND:
                    ui.error("Data unit tidak ditemukan.");
                    break;
                default:
                    showDispatch(result);
            }
        }

        private void showDispatch(DispatchService.DispatchResult result) {
            ui.success("UNIT BERHASIL DITUGASKAN");
            ui.field("ID unit", result.unit.id);
            ui.field("Pos asal", result.station.name + " (" + result.station.id + ")");
            ui.field("Estimasi waktu", result.minutes + " menit");
            StringBuilder route = new StringBuilder();
            List<Node> nodes = result.route;
            for (int i = 0; i < nodes.size(); i++) {
                route.append(nodes.get(i).id);
                if (i < nodes.size() - 1) route.append(" -> ");
            }
            ui.field("Rute", route.toString());
            ui.field("Status unit", "diubah menjadi BERTUGAS");
        }

        // INFO UNIT 
        private void searchUnit() {
            ui.header("[4] CARI UNIT BERDASARKAN ID (BINARY SEARCH)");
            String id = ui.readLine("ID unit (contoh U001): ");
            FireUnit unit = units.find(id);
            System.out.println();
            if (unit == null) {
                ui.error("Unit \"" + id + "\" tidak ditemukan.");
                return;
            }
            ui.success("Unit ditemukan.");
            ui.field("ID unit", unit.id);
            ui.field("Pos asal", unit.stationId);
            ui.field("Status", unit.statusName());
        }

        private void showUnits() {
            ui.header("[5] STATUS SELURUH UNIT PEMADAM");
            ui.showUnitTable(units.getAll());
            ui.divider();
            ui.info(units.availableCount() + " dari " + units.count() + " unit tersedia.");
        }

        private void finishUnit() {
            ui.header("[6] SELESAIKAN TUGAS UNIT");
            String id = ui.readLine("ID unit yang selesai bertugas: ");
            FireUnit unit = units.find(id);
            System.out.println();
            if (unit == null) {
                ui.error("Unit \"" + id + "\" tidak ditemukan.");
            } else if (unit.available) {
                ui.info("Unit " + unit.id + " memang sedang tersedia.");
            } else {
                unit.available = true;
                ui.success("Status " + unit.id + " sekarang TERSEDIA.");
            }
        }

        private void showNodes() {
            ui.header("[7] DAFTAR LOKASI / NODE GRAPH");
            ui.showNodeTable(graph.getNodes());
            ui.divider();
            ui.info("Total " + graph.size() + " node.");
        }
    }
}
