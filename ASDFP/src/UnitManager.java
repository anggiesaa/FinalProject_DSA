package FinalProjectASD;

//Data unit pemadam dan pencarian unit menggunakan Binary Search.
public class UnitManager {

    private final FireUnit[] units;

    public UnitManager() {

        units = new FireUnit[] {
            new FireUnit("U001", "P01", true),
            new FireUnit("U002", "P02", true),
            new FireUnit("U003", "P03", true),
            new FireUnit("U004", "P04", true)
        };
    }

    // Mengambil seluruh data unit
    public FireUnit[] getAll() {
        return units;
    }

    // Menghitung jumlah unit
    public int count() {
        return units.length;
    }

    // Menghitung unit yang tersedia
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