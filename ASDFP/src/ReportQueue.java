package FinalProjectASD;

import java.util.ArrayList;
import java.util.List;


public class ReportQueue {

    private FireReport[] reports = new FireReport[10];
    private int total = 0;
    private int reportCounter = 1;

    // Mengecek ID laporan
    public boolean containsId(String id) {
        for (int i = 0; i < total; i++) {
            if (reports[i].id.equalsIgnoreCase(id)) {
                return true;
            }
        }
        return false;
    }

    // Menambahkan laporan baru
    public FireReport add(String id, String locationId, int severity, int risk) {

        // Jika array penuh, kapasitas ditambah
        if (total == reports.length) {
            FireReport[] temp = new FireReport[reports.length * 2];

            for (int i = 0; i < total; i++) {
                temp[i] = reports[i];
            }

            reports = temp;
        }

        FireReport report = new FireReport(
            id, locationId, severity, reportCounter++, risk
        );

        insertionSortInsert(report);

        return report;
    }

    public boolean isEmpty() {
        return total == 0;
    }

    public int size() {
        return total;
    }

    // Melihat laporan paling depan
    public FireReport peek() {
        if (total == 0) {
            return null;
        }

        return reports[0];
    }

    // Mengambil laporan paling depan
    public FireReport poll() {
        if (total == 0) {
            return null;
        }

        FireReport report = reports[0];

        for (int i = 0; i < total - 1; i++) {
            reports[i] = reports[i + 1];
        }

        total--;
        reports[total] = null;

        return report;
    }

    // Mengambil seluruh laporan untuk ditampilkan di Main
    public List<FireReport> getAll() {
        List<FireReport> data = new ArrayList<FireReport>();

        for (int i = 0; i < total; i++) {
            data.add(reports[i]);
        }

        return data;
    }

    // Menentukan urutan prioritas laporan
    private static boolean comesBefore(FireReport a, FireReport b) {

        if (a.severity != b.severity) {
            return a.severity < b.severity;
        }

        if (a.reportOrder != b.reportOrder) {
            return a.reportOrder < b.reportOrder;
        }

        return a.risk > b.risk;
    }

    // ---------------- INSERTION SORT ----------------

    private void insertionSortInsert(FireReport report) {

        int posisi = 0;

        while (posisi < total && !comesBefore(report, reports[posisi])) {
            posisi++;
        }

        for (int i = total; i > posisi; i--) {
            reports[i] = reports[i - 1];
        }

        reports[posisi] = report;
        total++;
    }

    // ---------------- MERGE SORT ----------------

    public void sortAll() {
        if (total <= 1) {
            return;
        }

        mergeSort(reports, 0, total - 1);
    }

    private static void mergeSort(FireReport[] data, int awal, int akhir) {

        if (awal < akhir) {

            int tengah = (awal + akhir) / 2;

            mergeSort(data, awal, tengah);
            mergeSort(data, tengah + 1, akhir);

            merge(data, awal, tengah, akhir);
        }
    }

    private static void merge(FireReport[] data, int awal, int tengah, int akhir) {

        FireReport[] temp = new FireReport[akhir - awal + 1];

        int kiri = awal;
        int kanan = tengah + 1;
        int index = 0;

        while (kiri <= tengah && kanan <= akhir) {

            if (comesBefore(data[kiri], data[kanan])) {
                temp[index] = data[kiri];
                kiri++;
            } else {
                temp[index] = data[kanan];
                kanan++;
            }

            index++;
        }

        while (kiri <= tengah) {
            temp[index] = data[kiri];
            kiri++;
            index++;
        }

        while (kanan <= akhir) {
            temp[index] = data[kanan];
            kanan++;
            index++;
        }

        for (int i = 0; i < temp.length; i++) {
            data[awal + i] = temp[i];
        }
    }
}