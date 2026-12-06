import java.io.File;
import java.io.IOException;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

// ============================================================================
// 1. MESIN KARAKTER & MESIN KATA (Sesuai Algoritma Deskriptif Nomor 1)
// ============================================================================
public class MesinKata {

    private static String pita;
    private static int indeks;
    private static char cc;

    public static void start(String teks) {
        String aman = (teks == null) ? "" : teks;
        pita = aman.toLowerCase().replace('.', ' ') + ".";
        indeks = 0;
        cc = pita.charAt(indeks);

        while (!eop() && isPemisah(cc)) {
            adv();
        }
    }

    public static char getCC() {
        return cc;
    }

    public static boolean eop() {
        return cc == '.';
    }

    public static void adv() {
        if (indeks < pita.length() - 1) {
            indeks++;
            cc = pita.charAt(indeks);
        } else {
            cc = '.';
        }
    }

    public static boolean isPemisah(char c) {
        return !Character.isLetterOrDigit(c);
    }

    public static List<String> ekstrakSemuaKata(String teks) {
        List<String> hasil = new ArrayList<>();
        if (teks == null || teks.trim().isEmpty()) {
            return hasil;
        }

        start(teks);

        while (!eop()) {
            StringBuilder kata = new StringBuilder();
            while (!eop() && !isPemisah(cc)) {
                kata.append(cc);
                adv();
            }
            if (kata.length() > 0) {
                hasil.add(kata.toString());
            }
            while (!eop() && isPemisah(cc)) {
                adv();
            }
        }

        return hasil;
    }

    public static int hitungJumlahToken(String teks) {
        return ekstrakSemuaKata(teks).size();
    }

    public static void menuInputDokumen(HashTable databaseDokumen, Scanner input) {
        System.out.println("\n====== [1] INPUT & TOKENISASI TEKS DOKUMEN ======");
        System.out.println("1. Input Teks Langsung");
        System.out.println("2. Input Lokasi File (.pdf, .docx, .pptx, .txt)");
        System.out.print("Pilih metode input (1/2): ");
        String pilihan = input.nextLine().trim();

        if (pilihan.equals("1")) {
            System.out.print("Masukkan nama dokumen: ");
            String namaDokumen = input.nextLine().trim();
            if (namaDokumen.isEmpty()) {
                System.out.println("Nama dokumen tidak boleh kosong.");
                return;
            }
            System.out.print("Masukkan isi teks: ");
            String teks = input.nextLine();
            if (teks.trim().isEmpty()) {
                System.out.println("Isi teks tidak boleh kosong.");
                return;
            }
            databaseDokumen.put(namaDokumen, teks);
            List<String> token = ekstrakSemuaKata(teks);
            System.out.println("Tersimpan: " + namaDokumen + " | Jumlah token: " + token.size());
        } else if (pilihan.equals("2")) {
            System.out.print("Masukkan lokasi file: ");
            String lokasi = input.nextLine().trim().replace("\"", "");
            if (lokasi.isEmpty()) {
                System.out.println("Lokasi file tidak boleh kosong.");
                return;
            }
            try {
                File file = new File(lokasi);
                String teks = EkstraktorDokumen.bacaIsiFile(file);
                databaseDokumen.put(file.getName(), teks);
                List<String> token = ekstrakSemuaKata(teks);
                System.out.println("Tersimpan: " + file.getName() + " | Jumlah token: " + token.size());
            } catch (IOException e) {
                System.out.println("Gagal membaca dokumen: " + e.getMessage());
            }
        } else {
            System.out.println("Pilihan tidak valid.");
        }
    }
}

// ============================================================================
// 2. HASH TABLE (Polynomial Rolling Hash + Separate Chaining)
// ============================================================================
class HashTable {

    private static class HashNode {
        String key;
        String value;
        HashNode next;

        HashNode(String key, String value) {
            this.key = key;
            this.value = value;
            this.next = null;
        }
    }

    private HashNode[] buckets;
    private int kapasitas;
    private int jumlahElemen;
    private static final double MAX_LOAD_FACTOR = 0.75;

    public HashTable() {
        this(17);
    }

    public HashTable(int kapasitasAwal) {
        this.kapasitas = Math.max(1, kapasitasAwal);
        this.buckets = new HashNode[this.kapasitas];
        this.jumlahElemen = 0;
    }

    public int hitungIndeksHash(String key) {
        int hash = 0;
        for (int i = 0; i < key.length(); i++) {
            hash = 31 * hash + key.charAt(i);
        }
        return (hash & 0x7fffffff) % kapasitas;
    }

    public void put(String key, String value) {
        if (key == null || key.trim().isEmpty()) {
            throw new IllegalArgumentException("Nama dokumen tidak boleh kosong.");
        }
        int indeks = hitungIndeksHash(key);
        HashNode head = buckets[indeks];

        HashNode curr = head;
        while (curr != null) {
            if (curr.key.equals(key)) {
                curr.value = value;
                return;
            }
            curr = curr.next;
        }

        HashNode nodeBaru = new HashNode(key, value);
        nodeBaru.next = head;
        buckets[indeks] = nodeBaru;
        jumlahElemen++;

        if ((double) jumlahElemen / kapasitas > MAX_LOAD_FACTOR) {
            rehash();
        }
    }

    public String get(String key) {
        if (key == null) {
            return null;
        }
        int indeks = hitungIndeksHash(key);
        HashNode curr = buckets[indeks];
        while (curr != null) {
            if (curr.key.equals(key)) {
                return curr.value;
            }
            curr = curr.next;
        }
        return null;
    }

    public boolean containsKey(String key) {
        return get(key) != null;
    }

    public String remove(String key) {
        if (key == null) {
            return null;
        }
        int indeks = hitungIndeksHash(key);
        HashNode curr = buckets[indeks];
        HashNode prev = null;

        while (curr != null) {
            if (curr.key.equals(key)) {
                if (prev == null) {
                    buckets[indeks] = curr.next;
                } else {
                    prev.next = curr.next;
                }
                jumlahElemen--;
                return curr.value;
            }
            prev = curr;
            curr = curr.next;
        }
        return null;
    }

    public Set<String> keySet() {
        Set<String> daftarKey = new LinkedHashSet<>();
        for (int i = 0; i < kapasitas; i++) {
            HashNode curr = buckets[i];
            while (curr != null) {
                daftarKey.add(curr.key);
                curr = curr.next;
            }
        }
        return daftarKey;
    }

    public List<String> isiBucket(int index) {
        List<String> keys = new ArrayList<>();
        if (index < 0 || index >= kapasitas) {
            return keys;
        }
        HashNode curr = buckets[index];
        while (curr != null) {
            keys.add(curr.key);
            curr = curr.next;
        }
        return keys;
    }

    public int kapasitas() {
        return kapasitas;
    }

    public int size() {
        return jumlahElemen;
    }

    public double loadFactor() {
        return (double) jumlahElemen / kapasitas;
    }

    public boolean isEmpty() {
        return jumlahElemen == 0;
    }

    private void rehash() {
        HashNode[] bucketsLama = buckets;
        int kapasitasLama = kapasitas;

        kapasitas = kapasitasLama * 2 + 1;
        buckets = new HashNode[kapasitas];
        jumlahElemen = 0;

        for (int i = 0; i < kapasitasLama; i++) {
            HashNode curr = bucketsLama[i];
            while (curr != null) {
                put(curr.key, curr.value);
                curr = curr.next;
            }
        }
    }
}

// ============================================================================
// 3. SET (HIMPUNAN) & FILTER STOPWORDS (Jaccard Similarity)
// ============================================================================
class AnalisisHimpunan {

    private static final Set<String> STOPWORDS = new LinkedHashSet<>(Arrays.asList(
            "dengan", "adalah", "di", "ini", "sebagai", "dapat", "serta", "atau",
            "tidak", "itu", "dan", "juga", "oleh", "untuk", "dalam", "yang", "ke",
            "dari", "pada", "akan", "karena", "ada", "telah", "sudah", "bahwa",
            "the", "and", "of", "to", "in", "is", "for", "on", "with", "as", "by"
    ));

    public static synchronized List<String> getDaftarStopwords() {
        return new ArrayList<>(STOPWORDS);
    }

    public static synchronized boolean tambahStopword(String kata) {
        if (kata == null) {
            return false;
        }
        String bersih = kata.trim().toLowerCase();
        if (bersih.isEmpty() || STOPWORDS.contains(bersih)) {
            return false;
        }
        STOPWORDS.add(bersih);
        return true;
    }

    public static synchronized boolean hapusStopword(String kata) {
        if (kata == null) {
            return false;
        }
        return STOPWORDS.remove(kata.trim().toLowerCase());
    }

    public static synchronized Set<String> filterKataUnik(List<String> tokens) {
        Set<String> unik = new LinkedHashSet<>();
        for (String t : tokens) {
            if (t.length() > 1 && !STOPWORDS.contains(t)) {
                unik.add(t);
            }
        }
        return unik;
    }

    public static Set<String> irisan(Set<String> setA, Set<String> setB) {
        Set<String> hasil = new LinkedHashSet<>(setA);
        hasil.retainAll(setB);
        return hasil;
    }

    public static Set<String> gabungan(Set<String> setA, Set<String> setB) {
        Set<String> hasil = new LinkedHashSet<>(setA);
        hasil.addAll(setB);
        return hasil;
    }

    public static double hitungJaccardSimilarity(Set<String> setA, Set<String> setB) {
        Set<String> union = gabungan(setA, setB);
        if (union.isEmpty()) {
            return 0.0;
        }
        Set<String> inter = irisan(setA, setB);
        return (inter.size() * 100.0) / union.size();
    }
}

// ============================================================================
// 4. BINARY SEARCH TREE (BST) + IN-ORDER TRAVERSAL
// ============================================================================
class KamusBST {

    public static class EntriKata {
        public final String kata;
        public final int frekuensi;

        public EntriKata(String kata, int frekuensi) {
            this.kata = kata;
            this.frekuensi = frekuensi;
        }
    }

    private static class NodeBST {
        String kata;
        int frekuensi;
        NodeBST left;
        NodeBST right;

        NodeBST(String kata) {
            this.kata = kata;
            this.frekuensi = 1;
        }
    }

    private NodeBST root;
    private int jumlahNodeUnik;
    private int totalToken;

    public void insert(String kata) {
        if (kata == null || kata.isEmpty()) {
            return;
        }
        totalToken++;
        root = insertRekursif(root, kata);
    }

    private NodeBST insertRekursif(NodeBST curr, String kata) {
        if (curr == null) {
            jumlahNodeUnik++;
            return new NodeBST(kata);
        }
        int cmp = kata.compareTo(curr.kata);
        if (cmp < 0) {
            curr.left = insertRekursif(curr.left, kata);
        } else if (cmp > 0) {
            curr.right = insertRekursif(curr.right, kata);
        } else {
            curr.frekuensi++;
        }
        return curr;
    }

    public List<EntriKata> inOrderEntri() {
        List<EntriKata> hasil = new ArrayList<>();
        inOrderEntriRekursif(root, hasil);
        return hasil;
    }

    private void inOrderEntriRekursif(NodeBST node, List<EntriKata> hasil) {
        if (node == null) {
            return;
        }
        inOrderEntriRekursif(node.left, hasil);
        hasil.add(new EntriKata(node.kata, node.frekuensi));
        inOrderEntriRekursif(node.right, hasil);
    }

    public int jumlahNodeUnik() {
        return jumlahNodeUnik;
    }

    public int totalToken() {
        return totalToken;
    }

    public Map<String, Integer> sebagaiMap() {
        Map<String, Integer> map = new LinkedHashMap<>();
        for (EntriKata e : inOrderEntri()) {
            map.put(e.kata, e.frekuensi);
        }
        return map;
    }
}

// ============================================================================
// 5. QUICK SORT PERINGKAT KEMIRIPAN
// ============================================================================
class PeringkatKemiripan {

    public static class HasilBanding {
        public final String dokA;
        public final String dokB;
        public final double persentase;
        public final int jumlahIrisan;
        public final int jumlahGabungan;

        public HasilBanding(String dokA, String dokB, double persentase, int jumlahIrisan, int jumlahGabungan) {
            this.dokA = dokA;
            this.dokB = dokB;
            this.persentase = persentase;
            this.jumlahIrisan = jumlahIrisan;
            this.jumlahGabungan = jumlahGabungan;
        }
    }

    public static void quickSortMenurun(List<HasilBanding> list, int low, int high) {
        if (low < high) {
            int pi = partition(list, low, high);
            quickSortMenurun(list, low, pi - 1);
            quickSortMenurun(list, pi + 1, high);
        }
    }

    private static int partition(List<HasilBanding> list, int low, int high) {
        double pivot = list.get(high).persentase;
        int i = low - 1;
        for (int j = low; j < high; j++) {
            if (list.get(j).persentase >= pivot) {
                i++;
                HasilBanding temp = list.get(i);
                list.set(i, list.get(j));
                list.set(j, temp);
            }
        }
        HasilBanding temp = list.get(i + 1);
        list.set(i + 1, list.get(high));
        list.set(high, temp);
        return i + 1;
    }
}

// ============================================================================
// 6. LINKED LIST / STACK RIWAYAT PEMERIKSAAN (LIFO)
// ============================================================================
class RiwayatSesi {

    private static class NodeRiwayat {
        String catatan;
        NodeRiwayat next;

        NodeRiwayat(String catatan, NodeRiwayat next) {
            this.catatan = catatan;
            this.next = next;
        }
    }

    private NodeRiwayat top;
    private int count;

    public void push(String aksi) {
        String waktu = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm:ss"));
        top = new NodeRiwayat("[" + waktu + "] " + aksi, top);
        count++;
    }

    public String pop() {
        if (top == null) {
            return null;
        }
        String val = top.catatan;
        top = top.next;
        count--;
        return val;
    }

    public void clear() {
        top = null;
        count = 0;
    }

    public List<String> semuaRiwayat() {
        List<String> list = new ArrayList<>();
        NodeRiwayat curr = top;
        while (curr != null) {
            list.add(curr.catatan);
            curr = curr.next;
        }
        return list;
    }

    public int size() {
        return count;
    }
}
