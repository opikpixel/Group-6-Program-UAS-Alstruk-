import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;

/**
 * ============================================================================
 * MENU 5 - PERINGKAT KEMIRIPAN ANTAR MAHASISWA
 * ============================================================================
 * Sesuai README       : quickSort(), partition(), List<HasilKemiripan> & Quick Sort
 * Sesuai RPS          : Quick Sort & Binary Search
 * Sesuai Alg. Deskr.  : Nomor 4 - Algoritma Pengurutan Peringkat Kemiripan
 *                       (Quick Sort Descending)
 *
 * Dipanggil dari parent (PlagiScanLite.java):
 *   case 5 -> PeringkatKemiripan.jalankan(databaseDokumen, daftarSkor, stopwords, input);
 * ============================================================================
 */
public class PeringkatKemiripan {

    /** Satu elemen daftarSkor: hasil perbandingan sepasang dokumen. */
    public static class HasilKemiripan {
        String dokumenA;
        String dokumenB;
        double persen;

        HasilKemiripan(String dokumenA, String dokumenB, double persen) {
            this.dokumenA = dokumenA;
            this.dokumenB = dokumenB;
            this.persen = persen;
        }
    }

    // ========================================================================
    // PROSEDUR UTAMA MENU 5 (dipanggil parent)
    // ========================================================================
    public static void jalankan(HashMap<String, String> databaseDokumen,
                                List<HasilKemiripan> daftarSkor,
                                Set<String> stopwords,
                                Scanner input) {
        System.out.println();
        System.out.println("====== [5] PERINGKAT KEMIRIPAN ANTAR MAHASISWA ======");

        if (databaseDokumen.size() < 2) {
            System.out.println("Minimal harus ada 2 dokumen. Masukkan dokumen dulu lewat Menu 1.");
            return;
        }

        // Langkah 1: pasangkan setiap kombinasi dua dokumen unik (i, j)
        //            dan hitung skor kemiripannya ke dalam daftarSkor
        daftarSkor.clear();
        List<String> namaDokumen = new ArrayList<>(databaseDokumen.keySet());
        for (int i = 0; i < namaDokumen.size(); i++) {
            for (int j = i + 1; j < namaDokumen.size(); j++) {
                String dokA = namaDokumen.get(i);
                String dokB = namaDokumen.get(j);
                double skor = hitungSkor(databaseDokumen.get(dokA), databaseDokumen.get(dokB), stopwords);
                daftarSkor.add(new HasilKemiripan(dokA, dokB, skor));
            }
        }

        // Langkah 2: urutkan daftarSkor dengan Quick Sort (descending)
        quickSort(daftarSkor, 0, daftarSkor.size() - 1);

        // Langkah 3: tampilkan daftarSkor dari indeks 0 hingga akhir
        System.out.println("Peringkat kemiripan seluruh pasangan dokumen:");
        tampilkanDaftar(daftarSkor, daftarSkor.size());

        // Tambahan (RPS): Binary Search untuk menyaring pasangan >= batas
        System.out.print("\nTampilkan pasangan dengan kemiripan minimal berapa persen? (0-100): ");
        double batas = bacaPersen(input);
        int jumlah = binarySearch(daftarSkor, batas);

        System.out.printf("%nDitemukan %d pasangan dengan kemiripan >= %.2f%%%n", jumlah, batas);
        if (jumlah > 0) {
            tampilkanDaftar(daftarSkor, jumlah);
        }
    }

    // ========================================================================
    // QUICK SORT DESCENDING (Algoritma Deskriptif nomor 4, langkah 2)
    // ========================================================================
    public static void quickSort(List<HasilKemiripan> daftarSkor, int low, int high) {
        if (low < high) {
            int pivot = partition(daftarSkor, low, high);
            quickSort(daftarSkor, low, pivot - 1);    // sub-daftar kiri
            quickSort(daftarSkor, pivot + 1, high);   // sub-daftar kanan
        }
    }

    public static int partition(List<HasilKemiripan> daftarSkor, int low, int high) {
        // Tetapkan elemen paling kanan (high) sebagai nilai pivot
        double pivot = daftarSkor.get(high).persen;
        int i = low - 1;

        // Geser seluruh elemen yang persentasenya >= pivot ke sisi kiri penunjuk i
        for (int j = low; j < high; j++) {
            if (daftarSkor.get(j).persen >= pivot) {
                i++;
                tukar(daftarSkor, i, j);
            }
        }

        // Tukar posisi elemen pivot ke posisi i + 1, kembalikan sebagai titik bagi
        tukar(daftarSkor, i + 1, high);
        return i + 1;
    }

    private static void tukar(List<HasilKemiripan> daftarSkor, int a, int b) {
        HasilKemiripan temp = daftarSkor.get(a);
        daftarSkor.set(a, daftarSkor.get(b));
        daftarSkor.set(b, temp);
    }

    // ========================================================================
    // BINARY SEARCH (RPS Menu 5)
    // daftarSkor sudah terurut descending, cari posisi pertama yang < batas.
    // Posisi itu = jumlah pasangan yang kemiripannya >= batas.
    // ========================================================================
    public static int binarySearch(List<HasilKemiripan> daftarSkor, double batas) {
        int low = 0;
        int high = daftarSkor.size();

        while (low < high) {
            int mid = (low + high) / 2;
            if (daftarSkor.get(mid).persen >= batas) {
                low = mid + 1;   // masih memenuhi, cari ke kanan
            } else {
                high = mid;      // di bawah batas, cari ke kiri
            }
        }
        return low;
    }

    // ========================================================================
    // SKOR KEMIRIPAN - Jaccard Similarity (Algoritma Deskriptif nomor 2)
    // Ditulis di sini agar Menu 5 bisa berjalan tanpa menunggu Menu 2, dan
    // tidak melakukan riwayatCek.push() untuk setiap pasangan.
    // ========================================================================
    private static double hitungSkor(String teks1, String teks2, Set<String> stopwords) {
        // Langkah 1-3: token -> Set, lalu hapus stopwords
        Set<String> set1 = new HashSet<>(ekstrakKata(teks1));
        Set<String> set2 = new HashSet<>(ekstrakKata(teks2));
        if (stopwords != null) {
            set1.removeAll(stopwords);
            set2.removeAll(stopwords);
        }

        // Langkah 4: Irisan (Set1 ∩ Set2)
        Set<String> irisan = new HashSet<>(set1);
        irisan.retainAll(set2);

        // Langkah 5: Gabungan (Set1 ∪ Set2)
        Set<String> gabungan = new HashSet<>(set1);
        gabungan.addAll(set2);

        // Langkah 6-7
        if (gabungan.isEmpty()) {
            return 0.0;
        }
        return ((double) irisan.size() / gabungan.size()) * 100.0;
    }

    // ========================================================================
    // MESIN KATA (Algoritma Deskriptif nomor 1)
    // Salinan sederhana agar modul ini mandiri. Jika MesinKata.java (Menu 1)
    // sudah jadi, method ini boleh diganti dengan memanggil milik Menu 1.
    // ========================================================================
    private static String pita;
    private static int indeks;
    private static char cc;

    private static void adv() {
        indeks++;
        cc = pita.charAt(indeks);
    }

    private static boolean isPemisah(char c) {
        return c == ' ' || c == ',' || c == '\n' || c == '\t' || c == '!' || c == '?'
                || c == ';' || c == ':' || c == '"' || c == '(' || c == ')' || c == '\r';
    }

    private static List<String> ekstrakKata(String teks) {
        List<String> hasil = new ArrayList<>();

        // 1. Huruf kecil + marka akhir pita '.'
        //    (titik di tengah teks dijadikan spasi agar tidak menghentikan pita)
        pita = teks.toLowerCase().replace('.', ' ') + ".";

        // 2. Baca karakter pertama
        indeks = 0;
        cc = pita.charAt(indeks);

        // 3. Lewati pemisah di awal
        while (cc != '.' && isPemisah(cc)) {
            adv();
        }

        // 4. Ambil kata satu per satu sampai marka akhir
        while (cc != '.') {
            StringBuilder kata = new StringBuilder();
            while (cc != '.' && !isPemisah(cc)) {
                kata.append(cc);
                adv();
            }
            if (kata.length() > 0) {
                hasil.add(kata.toString());
            }
            while (cc != '.' && isPemisah(cc)) {
                adv();
            }
        }

        // 5. Kembalikan daftar token
        return hasil;
    }

    // ========================================================================
    // TAMPILAN & INPUT
    // ========================================================================
    private static void tampilkanDaftar(List<HasilKemiripan> daftarSkor, int jumlah) {
        String garis = "+------+----------------------+----------------------+------------+------------------+";
        System.out.println(garis);
        System.out.println("| Rank | Dokumen A            | Dokumen B            | Kemiripan  | Status           |");
        System.out.println(garis);
        for (int i = 0; i < jumlah; i++) {
            HasilKemiripan h = daftarSkor.get(i);
            System.out.printf("| %-4d | %-20s | %-20s | %8.2f %% | %-16s |%n",
                    i + 1, potong(h.dokumenA), potong(h.dokumenB), h.persen, status(h.persen));
        }
        System.out.println(garis);
    }

    private static String status(double persen) {
        if (persen >= 70) return "PLAGIAT TINGGI";
        if (persen >= 40) return "PERLU DICEK";
        return "AMAN";
    }

    private static String potong(String s) {
        return s.length() > 20 ? s.substring(0, 17) + "..." : s;
    }

    private static double bacaPersen(Scanner input) {
        while (true) {
            String baris = input.nextLine().trim().replace(",", ".");
            try {
                double n = Double.parseDouble(baris);
                if (n >= 0 && n <= 100) return n;
            } catch (NumberFormatException e) {
                // input bukan angka, minta ulang
            }
            System.out.print("Masukkan angka 0-100: ");
        }
    }
}