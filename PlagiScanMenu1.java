import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

/**
 * Menu 1 PlagiScan Lite: Ekstraksi dan Pembersihan Teks Dokumen.
 * Mengimplementasikan konsep Mesin Karakter (START, CC, INC, ADV, EOP)
 * dan Mesin Kata untuk menghasilkan daftar token lowercase tanpa tanda baca.
 */
public class PlagiScanMenu1 {

    /** Mesin Karakter: membaca teks satu karakter demi satu karakter. */
    private static class MesinKarakter {
        private final String pita;
        private int indeks;
        private char cc;

        MesinKarakter(String teks) {
            // Penanda akhir internal berbeda dari tanda titik dokumen.
            this.pita = teks + '\0';
            start();
        }

        // START: menginisialisasi posisi dan mengambil karakter pertama.
        private void start() {
            indeks = 0;
            cc = pita.charAt(indeks);
        }

        // CC: karakter yang sedang dibaca.
        private char getCC() {
            return cc;
        }

        // EOP: true jika sudah mencapai penanda akhir pita.
        private boolean eop() {
            return cc == '\0';
        }

        // INC: maju tepat satu karakter.
        private void inc() {
            if (!eop()) {
                indeks++;
                cc = pita.charAt(indeks);
            }
        }

        // ADV: melewati seluruh karakter pemisah sampai karakter berikutnya.
        private void adv() {
            while (!eop() && isPemisah(cc)) {
                inc();
            }
        }
    }

    /**
     * Memecah teks menjadi token lowercase tanpa tanda baca.
     * Metode ini dapat dipanggil langsung oleh modul anggota kelompok lain.
     */
    public static List<String> ekstrakToken(String teks) {
        List<String> hasil = new ArrayList<>();
        if (teks == null || teks.isEmpty()) {
            return hasil;
        }

        String teksNormal = teks.toLowerCase(Locale.ROOT);
        MesinKarakter mesin = new MesinKarakter(teksNormal);

        // Lewati pemisah di awal teks.
        mesin.adv();

        // Ambil kata demi kata sampai EOP.
        while (!mesin.eop()) {
            StringBuilder kata = new StringBuilder();

            while (!mesin.eop() && !isPemisah(mesin.getCC())) {
                kata.append(mesin.getCC());
                mesin.inc();
            }

            if (kata.length() > 0) {
                hasil.add(kata.toString());
            }

            // Lewati pemisah sebelum kata berikutnya.
            mesin.adv();
        }

        return hasil;
    }

    /** Pemisah: whitespace atau karakter selain huruf dan angka. */
    private static boolean isPemisah(char karakter) {
        return Character.isWhitespace(karakter) || !Character.isLetterOrDigit(karakter);
    }

    /** Menggabungkan token menjadi teks bersih yang dipisahkan satu spasi. */
    public static String bersihkanTeks(String teks) {
        return String.join(" ", ekstrakToken(teks));
    }

    private static void tampilkanHasil(String namaFile, String teksAsli) {
        List<String> token = ekstrakToken(teksAsli);

        System.out.println("\n========== HASIL MENU 1: EKSTRAKSI TEKS ==========");
        System.out.println("Nama dokumen       : " + namaFile);
        System.out.println("Jumlah token       : " + token.size());
        System.out.println("\nTeks setelah dibersihkan:");
        System.out.println(bersihkanTeks(teksAsli));
        System.out.println("\nDaftar token:");

        if (token.isEmpty()) {
            System.out.println("Tidak ada kata yang dapat diekstraksi.");
        } else {
            for (int i = 0; i < token.size(); i++) {
                System.out.printf("%d. %s%n", i + 1, token.get(i));
            }
        }
        System.out.println("==================================================");
    }

public static void main(String[] args) {
    Scanner scanner = new Scanner(System.in);
    String lokasiFile;

    System.out.println("===============================================");
    System.out.println("       PLAGISCAN LITE - MENU 1                 ");
    System.out.println("       EKSTRAKSI & PEMBERSIHAN TEKS            ");
    System.out.println("===============================================");

    if (args.length > 0) {
        lokasiFile = String.join(" ", args);
    } else {
        System.out.print("Masukkan lokasi file .txt: ");
        lokasiFile = scanner.nextLine().trim();
    }

    if (lokasiFile.isEmpty()) {
        System.out.println("Lokasi file tidak boleh kosong.");
        scanner.close();
        return;
    }

    try {
        Path path = Path.of(lokasiFile);
        String teks = Files.readString(path, StandardCharsets.UTF_8);
        tampilkanHasil(path.getFileName().toString(), teks);

    } catch (IOException e) {
        System.out.println("Gagal membaca dokumen: " + e.getMessage());
        System.out.println("Pastikan lokasi file benar dan file dapat diakses.");

    } catch (java.nio.file.InvalidPathException e) {
        System.out.println("Format lokasi file tidak valid: " + e.getMessage());
    }

    // Menutup Scanner setelah seluruh proses selesai
    scanner.close();
  }
}