/** Satu laporan kebakaran dalam antrean. */
public class FireReport {
    public static final int BERAT = 1;
    public static final int SEDANG = 2;
    public static final int RINGAN = 3;

    public final String id;
    public final String locationId;
    public final int severity;     // 1 = Berat, 2 = Sedang, 3 = Ringan
    public final int reportOrder;  // angka lebih kecil berarti laporan lebih dahulu
    public final int risk;

    public FireReport(String id, String locationId, int severity, int reportOrder, int risk) {
        this.id = id;
        this.locationId = locationId;
        this.severity = severity;
        this.reportOrder = reportOrder;
        this.risk = risk;
    }

    public String severityName() {
        if (severity == BERAT) return "BERAT";
        if (severity == SEDANG) return "SEDANG";
        return "RINGAN";
    }
}
