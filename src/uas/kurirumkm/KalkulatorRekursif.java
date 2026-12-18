package uas.kurirumkm;

import java.util.List;

// Menyediakan perhitungan berbasis rekursi untuk rekap nilai pesanan dan stok per kategori
public class KalkulatorRekursif {

    // Menjumlahkan subtotal seluruh pesanan secara rekursif mulai dari indeks tertentu
    public int totalNilaiPesanan(List<Pesanan> daftar, int indeks) {
        // Base case: berhenti jika daftar null atau indeks sudah mencapai akhir list
        if (daftar == null || indeks >= daftar.size()) {
            return 0;
        }

        // Recursive case: ambil subtotal elemen saat ini lalu lanjut ke indeks berikutnya
        return daftar.get(indeks).getSubtotal() + totalNilaiPesanan(daftar, indeks + 1);
    }

    // Menghitung total stok produk pada kategori tertentu secara rekursif
    public int totalStokKategori(List<Produk> daftar, String kategori, int indeks) {
        // Base case: berhenti jika daftar null atau indeks sudah melewati elemen terakhir
        if (daftar == null || indeks >= daftar.size()) {
            return 0;
        }

        Produk p = daftar.get(indeks);
        // Hitung stok hanya jika kategori produk cocok (mengabaikan perbedaan huruf besar/kecil)
        int tambah = p.kategori.equalsIgnoreCase(kategori) ? p.stok : 0;

        // Recursive case: gabungkan nilai saat ini dengan hasil dari indeks berikutnya
        return tambah + totalStokKategori(daftar, kategori, indeks + 1);
    }
}