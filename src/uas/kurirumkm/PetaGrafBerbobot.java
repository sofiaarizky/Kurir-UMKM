package uas.kurirumkm;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

// Merepresentasikan peta lokasi pengiriman sebagai graf berbobot untuk penelusuran dan pencarian rute terpendek
public class PetaGrafBerbobot {

    // Menyimpan titik tujuan dan bobot (misalnya jarak atau biaya) dari satu sisi graf
    private static class Sisi {
        int tujuan;
        int bobot;

        Sisi(int tujuan, int bobot) {
            this.tujuan = tujuan;
            this.bobot = bobot;
        }
    }

    private String[] namaTitik;
    private int jumlahTitik;
    private boolean berarah;
    private List<List<Sisi>> adj; // Adjacency list untuk menyimpan daftar sisi tiap titik

    public PetaGrafBerbobot(String[] namaTitik, boolean berarah) {
        this.namaTitik = namaTitik;
        this.jumlahTitik = namaTitik.length;
        this.berarah = berarah;
        this.adj = new ArrayList<>();
        for (int i = 0; i < jumlahTitik; i++) {
            adj.add(new ArrayList<>());
        }
    }

    public boolean adaTitik(String nama) {
        return idx(nama) != -1;
    }

    // Mencari indeks titik berdasarkan nama (mengabaikan spasi tepi dan huruf besar/kecil)
    private int idx(String nama) {
        if (nama == null) {
            return -1;
        }
        for (int i = 0; i < jumlahTitik; i++) {
            if (namaTitik[i].equalsIgnoreCase(nama.trim())) {
                return i;
            }
        }
        return -1;
    }

    // Menambahkan sisi berbobot antar dua titik; jika graf tidak berarah, sisi ditambahkan dua arah
    public void addEdge(String a, String b, int bobot) {
        int u = idx(a);
        int v = idx(b);
        if (u == -1 || v == -1 || bobot < 0) {
            return;
        }
        adj.get(u).add(new Sisi(v, bobot));
        if (!berarah) {
            adj.get(v).add(new Sisi(u, bobot));
        }
    }

    public List<String> dfs(String mulai) {
        List<String> urutan = new ArrayList<>();
        int s = idx(mulai);
        if (s == -1) {
            return urutan;
        }
        boolean[] dikunjungi = new boolean[jumlahTitik];
        dfsRec(s, dikunjungi, urutan);
        return urutan;
    }

    // Penelusuran Depth-First Search secara rekursif ke tetangga yang belum dikunjungi
    private void dfsRec(int u, boolean[] dikunjungi, List<String> urutan) {
        dikunjungi[u] = true;
        urutan.add(namaTitik[u]);
        for (Sisi e : adj.get(u)) {
            if (!dikunjungi[e.tujuan]) {
                dfsRec(e.tujuan, dikunjungi, urutan);
            }
        }
    }

    // BFS menggunakan array antrean manual (tanpa java.util.ArrayDeque / LinkedList)
    public List<String> bfs(String mulai) {
        List<String> urutan = new ArrayList<>();
        int s = idx(mulai);
        if (s == -1) {
            return urutan;
        }
        boolean[] dikunjungi = new boolean[jumlahTitik];
        int[] antreanManual = new int[jumlahTitik];
        int depan = 0;
        int belakang = 0;

        dikunjungi[s] = true;
        antreanManual[belakang++] = s;

        while (depan < belakang) {
            int u = antreanManual[depan++];
            urutan.add(namaTitik[u]);
            for (Sisi e : adj.get(u)) {
                if (!dikunjungi[e.tujuan]) {
                    dikunjungi[e.tujuan] = true;
                    antreanManual[belakang++] = e.tujuan;
                }
            }
        }
        return urutan;
    }

    public List<String> cariJalurDFS(String mulai, String tujuan) {
        List<String> jalur = new ArrayList<>();
        int s = idx(mulai);
        int t = idx(tujuan);
        if (s == -1 || t == -1) {
            return jalur;
        }
        boolean[] dikunjungi = new boolean[jumlahTitik];
        cariJalurRec(s, t, dikunjungi, jalur);
        return jalur;
    }

    // Mencari satu jalur dari titik saat ini ke target dengan backtracking jika buntu
    private boolean cariJalurRec(int u, int target, boolean[] dikunjungi, List<String> jalur) {
        dikunjungi[u] = true;
        jalur.add(namaTitik[u]);
        if (u == target) {
            return true;
        }
        for (Sisi e : adj.get(u)) {
            if (!dikunjungi[e.tujuan]) {
                if (cariJalurRec(e.tujuan, target, dikunjungi, jalur)) {
                    return true;
                }
            }
        }
        // Batalkan pilihan titik ini jika tidak mengarah ke tujuan
        jalur.remove(jalur.size() - 1);
        return false;
    }

    // Dijkstra untuk jalur bobot terpendek
    public List<String> cariJalurTerpendekDijkstra(String mulai, String tujuan) {
        List<String> jalur = new ArrayList<>();
        int s = idx(mulai);
        int t = idx(tujuan);
        if (s == -1 || t == -1) {
            return jalur;
        }

        int[] jarak = new int[jumlahTitik];
        int[] sebelumnya = new int[jumlahTitik];
        boolean[] tetap = new boolean[jumlahTitik];
        Arrays.fill(jarak, Integer.MAX_VALUE);
        Arrays.fill(sebelumnya, -1);
        jarak[s] = 0;

        for (int iter = 0; iter < jumlahTitik; iter++) {
            // Pilih simpul yang belum tetap dengan jarak akumulasi terkecil
            int u = -1;
            int minJarak = Integer.MAX_VALUE;
            for (int i = 0; i < jumlahTitik; i++) {
                if (!tetap[i] && jarak[i] < minJarak) {
                    minJarak = jarak[i];
                    u = i;
                }
            }
            if (u == -1 || u == t) {
                break;
            }
            tetap[u] = true;

            // Relaksasi jarak tetangga jika jalur lewat u menghasilkan total bobot lebih kecil
            for (Sisi e : adj.get(u)) {
                if (!tetap[e.tujuan] && jarak[u] != Integer.MAX_VALUE) {
                    int calon = jarak[u] + e.bobot;
                    if (calon < jarak[e.tujuan]) {
                        jarak[e.tujuan] = calon;
                        sebelumnya[e.tujuan] = u;
                    }
                }
            }
        }

        if (jarak[t] == Integer.MAX_VALUE) {
            return jalur;
        }

        // Susun rute dari tujuan ke titik awal lalu balikkan urutannya
        int curr = t;
        while (curr != -1) {
            jalur.add(namaTitik[curr]);
            curr = sebelumnya[curr];
        }
        Collections.reverse(jalur);
        return jalur;
    }

    // Menghitung total bobot sepanjang urutan titik pada jalur yang diberikan
    public int hitungTotalBobot(List<String> jalur) {
        if (jalur == null || jalur.size() < 2) {
            return 0;
        }
        int total = 0;
        for (int i = 0; i < jalur.size() - 1; i++) {
            int u = idx(jalur.get(i));
            int v = idx(jalur.get(i + 1));
            if (u != -1 && v != -1) {
                for (Sisi e : adj.get(u)) {
                    if (e.tujuan == v) {
                        total += e.bobot;
                        break;
                    }
                }
            }
        }
        return total;
    }
}