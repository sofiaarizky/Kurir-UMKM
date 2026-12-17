package uas.kurirumkm;

// Merepresentasikan data kurir pengantar beserta wilayah tugasnya
public class Kurir {
    String idKurir;
    String nama;
    String wilayah;

    public Kurir(String idKurir, String nama, String wilayah) {
        this.idKurir = idKurir;
        this.nama = nama;
        this.wilayah = wilayah;
    }

    // Format ringkas agar mudah ditampilkan pada daftar atau komponen pilihan di GUI
    @Override
    public String toString() {
        return idKurir + " - " + nama + " (" + wilayah + ")";
    }
}