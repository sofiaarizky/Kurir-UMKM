package uas.kurirumkm;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.List;

// Mengelola proses baca dan tulis data Produk serta Pesanan ke file CSV
public class CsvManager {

    // Membaca data produk dari file CSV; mengembalikan list kosong jika file belum tersedia
    public static List<Produk> bacaProduk(String namaFile) {
        List<Produk> list = new ArrayList<>();
        File f = new File(namaFile);
        if (!f.exists()) {
            return list;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String baris;
            boolean barisPertama = true;
            while ((baris = br.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }
                // Melewati baris header jika baris pertama merupakan nama kolom CSV
                if (barisPertama && baris.toLowerCase().startsWith("sku,")) {
                    barisPertama = false;
                    continue;
                }
                barisPertama = false;

                // Memecah kolom CSV dan mengonversi stok serta harga ke tipe integer
                String[] bagian = baris.split(",");
                if (bagian.length >= 5) {
                    String sku = bagian[0].trim();
                    String nama = bagian[1].trim();
                    String kategori = bagian[2].trim();
                    int stok = Integer.parseInt(bagian[3].trim());
                    int harga = Integer.parseInt(bagian[4].trim());
                    list.add(new Produk(sku, nama, kategori, stok, harga));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Gagal baca " + namaFile + ": " + e.getMessage());
        }
        return list;
    }

    // Menulis ulang seluruh data produk ke file CSV beserta baris headernya
    public static void simpanProduk(String namaFile, List<Produk> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(namaFile))) {
            pw.println("sku,nama,kategori,stok,harga");
            for (Produk p : list) {
                pw.println(p.toCsv());
            }
        } catch (IOException e) {
            System.out.println("Gagal simpan " + namaFile + ": " + e.getMessage());
        }
    }

    // Membaca riwayat transaksi/pesanan dari file CSV; mengembalikan list kosong jika file belum ada
    public static List<Pesanan> bacaTransaksi(String namaFile) {
        List<Pesanan> list = new ArrayList<>();
        File f = new File(namaFile);
        if (!f.exists()) {
            return list;
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String baris;
            boolean barisPertama = true;
            while ((baris = br.readLine()) != null) {
                if (baris.trim().isEmpty()) {
                    continue;
                }
                // Melewati baris header jika baris pertama merupakan nama kolom transaksi
                if (barisPertama && baris.toLowerCase().startsWith("idpesanan,")) {
                    barisPertama = false;
                    continue;
                }
                barisPertama = false;

                // Memecah 8 kolom utama data pesanan dan mengonversi jumlah serta harga satuan
                String[] bagian = baris.split(",");
                if (bagian.length >= 8) {
                    String idPesanan = bagian[0].trim();
                    String sku = bagian[1].trim();
                    String namaProduk = bagian[2].trim();
                    String kategori = bagian[3].trim();
                    int jumlah = Integer.parseInt(bagian[4].trim());
                    int hargaSatuan = Integer.parseInt(bagian[5].trim());
                    String tujuan = bagian[6].trim();
                    String status = bagian[7].trim();
                    list.add(new Pesanan(idPesanan, sku, namaProduk, kategori,
                            jumlah, hargaSatuan, tujuan, status));
                }
            }
        } catch (IOException | NumberFormatException e) {
            System.out.println("Gagal baca " + namaFile + ": " + e.getMessage());
        }
        return list;
    }

    // Menulis ulang seluruh data pesanan ke file CSV beserta baris headernya
    public static void simpanTransaksi(String namaFile, List<Pesanan> list) {
        try (PrintWriter pw = new PrintWriter(new FileWriter(namaFile))) {
            pw.println("idPesanan,sku,namaProduk,kategori,jumlah,hargaSatuan,tujuan,status");
            for (Pesanan ps : list) {
                pw.println(ps.toCsv());
            }
        } catch (IOException e) {
            System.out.println("Gagal simpan " + namaFile + ": " + e.getMessage());
        }
    }
}