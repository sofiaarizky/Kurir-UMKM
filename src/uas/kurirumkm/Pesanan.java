package uas.kurirumkm;

// Merepresentasikan data transaksi pesanan pelanggan, rincian produk, tujuan pengiriman, dan statusnya
public class Pesanan {
    String idPesanan;
    String sku;
    String namaProduk;
    String kategori;
    int jumlah;
    int hargaSatuan;
    String tujuan;
    String status;

    public Pesanan(String idPesanan, String sku, String namaProduk, String kategori,
                   int jumlah, int hargaSatuan, String tujuan, String status) {
        this.idPesanan = idPesanan;
        this.sku = sku;
        this.namaProduk = namaProduk;
        this.kategori = kategori;
        this.jumlah = jumlah;
        this.hargaSatuan = hargaSatuan;
        this.tujuan = tujuan;
        this.status = status;
    }

    // Menghitung total harga item pesanan berdasarkan jumlah dikali harga satuan
    public int getSubtotal() {
        return jumlah * hargaSatuan;
    }

    // Mengubah atribut pesanan menjadi satu baris CSV sesuai urutan kolom pada CsvManager
    public String toCsv() {
        return idPesanan + "," + sku + "," + namaProduk + "," + kategori + ","
                + jumlah + "," + hargaSatuan + "," + tujuan + "," + status;
    }

    @Override
    public String toString() {
        return idPesanan + " | " + namaProduk + " (" + jumlah + "x) -> "
                + tujuan + " [" + status + "] Rp" + getSubtotal();
    }
}