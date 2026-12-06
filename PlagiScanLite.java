import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Scanner;
/**
 * PlagiScan Lite - Alat Deteksi Kemiripan Tugas & Analisis Teks Dokumen
 * Tanpa AI berat: murni Mesin Kata, Hash Table, Set, BST, Sorting, dan Linked List/Stack.
 */
public class PlagiScanLite {

    private static final Scanner input = new Scanner(System.in);

     // ===== VARIABEL GLOBAL =====
    static HashMap<String, String> databaseDokumen = new LinkedHashMap<>();            // diisi Menu 1
    static HashSet<String> stopwords = new HashSet<>();                                 // diisi Menu 3
    static List<PeringkatKemiripan.HasilKemiripan> daftarSkor = new ArrayList<>();      // Menu 5

    public static void main(String[] args) {
        tampilkanPembukaan();

        int pilihan;
        do {
            tampilkanMenu();
            pilihan = bacaAngka();
            switch (pilihan) {
                case 1 -> System.out.println(">> [1] Ekstraksi & Pembersihan Teks (segera hadir)");
                case 2 -> System.out.println(">> [2] Indexing Sidik Jari Kalimat (segera hadir)");
                case 3 -> System.out.println(">> [3] Filter Stopwords & Kata Unik (segera hadir)");
                case 4 -> System.out.println(">> [4] Kamus Frekuensi Kata Terurut (segera hadir)");
                case 5 -> PeringkatKemiripan.jalankan(databaseDokumen, daftarSkor, stopwords, input);
                case 6 -> System.out.println(">> [6] Riwayat Pemeriksaan Dokumen (segera hadir)");
                case 0 -> System.out.println("Terima kasih telah menggunakan PlagiScan Lite!");
                default -> System.out.println("Pilihan tidak valid, coba lagi.");
            }
        } while (pilihan != 0);
    }

    private static void tampilkanPembukaan() {
        System.out.println("==============================================");
        System.out.println("               PLAGISCAN LITE                 ");
        System.out.println("  Alat Deteksi Kemiripan Tugas & Analisis Teks");
        System.out.println("==============================================");
    }

    private static void tampilkanMenu() {
        System.out.println();
        System.out.println("---------------- MENU UTAMA ------------------");
        System.out.println("1. Ekstraksi & Pembersihan Teks Dokumen");
        System.out.println("2. Indexing Sidik Jari Kalimat (Fingerprinting)");
        System.out.println("3. Filter Kata Umum (Stopwords) & Kata Unik");
        System.out.println("4. Kamus Frekuensi Kata Terurut");
        System.out.println("5. Peringkat Kemiripan Antar Mahasiswa");
        System.out.println("6. Riwayat Pemeriksaan Dokumen");
        System.out.println("0. Keluar");
        System.out.print("Pilih menu: ");
    }

    private static int bacaAngka() {
        while (!input.hasNextInt()) {
            input.next();
            System.out.print("Masukkan angka: ");
        }
        int n = input.nextInt();
        input.nextLine();
        return n;
    }
}
