/** Satu unit pemadam yang berpangkalan di sebuah pos. */
public class FireUnit {
    public final String id;
    public final String stationId;
    public boolean available;

    public FireUnit(String id, String stationId, boolean available) {
        this.id = id;
        this.stationId = stationId;
        this.available = available;
    }

    public String statusName() {
        return available ? "TERSEDIA" : "BERTUGAS";
    }
}
