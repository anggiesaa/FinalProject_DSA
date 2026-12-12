
/** Data unit pemadam dan pencarian unit (Binary Search). */
public class UnitManager {

    private final FireUnit[] units;

    public UnitManager() {

        units = new FireUnit[] {

            // Pos P01
            new FireUnit("U001", "P01", true),
            new FireUnit("U002", "P01", true),
            new FireUnit("U003", "P01", true),
            new FireUnit("U004", "P01", true),

            // Pos P02
            new FireUnit("U005", "P02", true),
            new FireUnit("U006", "P02", true),
            new FireUnit("U007", "P02", true),
            new FireUnit("U008", "P02", true),

            // Pos P03
            new FireUnit("U009", "P03", true),
            new FireUnit("U010", "P03", true),
            new FireUnit("U011", "P03", true),
            new FireUnit("U012", "P03", true),

            // Pos P04
            new FireUnit("U013", "P04", true),
            new FireUnit("U014", "P04", true),
            new FireUnit("U015", "P04", true),
            new FireUnit("U016", "P04", true)
        };
    }

    public FireUnit[] getAll() {
        return units;
    }

    public int count() {
        return units.length;
    }

    public int availableCount() {

        int jumlah = 0;

        for (int i = 0; i < units.length; i++) {
            if (units[i].available) {
                jumlah++;
            }
        }

        return jumlah;
    }

    // Mencari unit tersedia berdasarkan pos
    public FireUnit findAvailableAtStation(String stationId) {

        for (int i = 0; i < units.length; i++) {

            if (units[i].stationId.equals(stationId)
                    && units[i].available) {
                return units[i];
            }
        }

        return null;
    }

    // ---------------- BINARY SEARCH ----------------

    // Mencari unit berdasarkan ID
    public FireUnit find(String targetId) {

        int awal = 0;
        int akhir = units.length - 1;

        while (awal <= akhir) {

            int tengah = (awal + akhir) / 2;

            int hasil = units[tengah].id.compareToIgnoreCase(targetId);

            if (hasil == 0) {
                return units[tengah];
            } else if (hasil < 0) {
                awal = tengah + 1;
            } else {
                akhir = tengah - 1;
            }
        }

        return null;
    }
}