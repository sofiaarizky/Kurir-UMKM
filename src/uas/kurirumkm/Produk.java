package uas.kurirumkm;

// Merepresentasikan data produk UMKM beserta stok, harga satuan, dan format keluaran CSV/teks
public class Produk {
    String sku;
    String nama;
    String kategori;
    int stok;
    int harga;

    public Produk(String sku, String nama, String kategori, int stok, int harga) {
        this.sku = sku;
        this.nama = nama;
        this.kategori = kategori;
        this.stok = stok;
        this.harga = harga;
    }

    // Menghitung total harga berdasarkan harga satuan produk dikali jumlah item
    public int getSubtotal(int jumlah) {
        return harga * jumlah;
    }

    // Mengubah data produk menjadi baris CSV sesuai urutan kolom pada CsvManager
    public String toCsv() {
        return sku + "," + nama + "," + kategori + "," + stok + "," + harga;
    }

    @Override
    public String toString() {
        return sku + " | " + nama + " | " + kategori + " | stok: " + stok + " | Rp" + harga;
    }
}