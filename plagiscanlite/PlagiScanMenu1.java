import java.io.File;
import java.io.IOException;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.util.List;
import java.util.Scanner;

public class PlagiScanMenu1 {

    public static class MesinKarakter {
        private final String pita;
        private int indeks;
        private char cc;

        public MesinKarakter(String teks) {
            String aman = (teks == null) ? "" : teks;
            this.pita = bersihkanTeks(aman) + ".";
            this.indeks = 0;
            this.cc = this.pita.charAt(0);
        }

        public void start() {
            this.indeks = 0;
            this.cc = this.pita.charAt(0);
            while (!eop() && isPemisah(this.cc)) {
                adv();
            }
        }

        public char getCC() {
            return this.cc;
        }

        public boolean eop() {
            return this.cc == '.';
        }

        public void inc() {
            if (this.indeks < this.pita.length() - 1) {
                this.indeks++;
                this.cc = this.pita.charAt(this.indeks);
            } else {
                this.cc = '.';
            }
        }

        public void adv() {
            inc();
        }

        public static boolean isPemisah(char c) {
            return !Character.isLetterOrDigit(c);
        }

        public static String bersihkanTeks(String teks) {
            return teks.toLowerCase().replace('.', ' ');
        }

        public List<String> ekstrakToken() {
            return MesinKata.ekstrakSemuaKata(this.pita);
        }
    }

    public static void tampilkanHasil(String namaDokumen, String teks) {
        List<String> tokens = MesinKata.ekstrakSemuaKata(teks);
        System.out.println("\n=== HASIL EKSTRAKSI & TOKENISASI ===");
        System.out.println("Nama Dokumen : " + namaDokumen);
        System.out.println("Jumlah Token : " + tokens.size());
        System.out.println("Daftar Token : " + tokens);
    }

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        System.out.println("=== PLAGISCAN LITE - MENU 1 (INPUT & TOKENISASI) ===");
        System.out.print("Masukkan lokasi file (.pdf / .docx / .pptx / .txt): ");
        String lokasiFile = scanner.nextLine().trim().replace("\"", "");

        if (lokasiFile.isEmpty()) {
            System.out.println("Lokasi file tidak boleh kosong.");
            scanner.close();
            return;
        }

        try {
            Path path = Path.of(lokasiFile);
            File file = path.toFile();
            String teks = EkstraktorDokumen.bacaIsiFile(file);
            tampilkanHasil(path.getFileName().toString(), teks);
        } catch (IOException e) {
            System.out.println("Gagal membaca dokumen: " + e.getMessage());
            System.out.println("Pastikan lokasi file benar dan file dapat diakses.");
        } catch (InvalidPathException e) {
            System.out.println("Format lokasi file tidak valid: " + e.getMessage());
        } finally {
            scanner.close();
        }
    }
}
