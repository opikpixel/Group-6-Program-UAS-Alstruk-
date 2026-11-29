import java.util.ArrayList;
import java.util.LinkedList;
import java.util.Queue;
 
public class BFS {
    private int jumlahSimpul;
    private ArrayList<ArrayList<Integer>> adj;
 
    public BFS(int jumlahSimpul) {
        this.jumlahSimpul = jumlahSimpul;
        adj = new ArrayList<>();
        for (int i = 0; i < jumlahSimpul; i++) {
            adj.add(new ArrayList<>());
        }
    }
 
    public void tambahSisi(int u, int v) {
        adj.get(u).add(v);
        adj.get(v).add(u);
    }
 
    public void bfs(int awal) {
        boolean[] dikunjungi = new boolean[jumlahSimpul];
        int[] level = new int[jumlahSimpul];  // jarak dari simpul awal
        Queue<Integer> antrean = new LinkedList<>();  // Queue (FIFO)
 
        dikunjungi[awal] = true;
        level[awal] = 0;
        antrean.add(awal);  // enqueue simpul awal
 
        System.out.println("Urutan BFS dari " + (char) ('A' + awal) + " :");
        while (!antrean.isEmpty()) {
            int u = antrean.poll();  // dequeue: ambil simpul paling depan
            System.out.println("  " + (char) ('A' + u)
                    + "  (level " + level[u] + ")");
 
            for (int v : adj.get(u)) {  // periksa semua tetangga u
                if (!dikunjungi[v]) {
                    dikunjungi[v] = true;  // cegah masuk antrean 2x
                    level[v] = level[u] + 1;
                    antrean.add(v);  // enqueue tetangga baru
                }
            }
        }
    }
 
    public void jalurTerpendek(int awal, int tujuan) {
        boolean[] dikunjungi = new boolean[jumlahSimpul];
        int[] induk = new int[jumlahSimpul];
        for (int i = 0; i < jumlahSimpul; i++) induk[i] = -1;
        Queue<Integer> antrean = new LinkedList<>();
 
        dikunjungi[awal] = true;
        antrean.add(awal);
        while (!antrean.isEmpty()) {
            int u = antrean.poll();
            for (int v : adj.get(u)) {
                if (!dikunjungi[v]) {
                    dikunjungi[v] = true;
                    induk[v] = u;
                    antrean.add(v);
                }
            }
        }
 
        String jalur = "";
        int jumlahSisi = 0;
        for (int x = tujuan; x != -1; x = induk[x]) {
            jalur = (char) ('A' + x) + (x == tujuan ? "" : " -> ") + jalur;
            if (induk[x] != -1) jumlahSisi++;
        }
        System.out.println("Jalur terpendek " + (char) ('A' + awal) + " ke "
                + (char) ('A' + tujuan) + " : " + jalur
                + "  (" + jumlahSisi + " sisi)");
    }
 
    public static void main(String[] args) {
        BFS g = new BFS(6);
        g.tambahSisi(0, 1);  // A-B
        g.tambahSisi(0, 2);  // A-C
        g.tambahSisi(1, 3);  // B-D
        g.tambahSisi(1, 4);  // B-E
        g.tambahSisi(2, 5);  // C-F
        g.bfs(0);
        g.jalurTerpendek(0, 5);
    }
}
