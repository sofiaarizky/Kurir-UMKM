# KurirUMKM

Aplikasi **KurirUMKM** adalah aplikasi desktop berbasis Java Swing untuk membantu pengelolaan katalog produk, antrean pesanan, riwayat aktivitas, penjadwalan kurir, serta alur pengiriman dan pencarian pada layanan kurir UMKM. Proyek ini disusun sebagai tugas mata kuliah **Algoritma dan Struktur Data** (Semester 3).

## Struktur Kelas & Modul Utama (`src/uas/kurirumkm/`)

- **Model & Katalog**
  - `Produk.java` — representasi data produk UMKM.
  - `Pesanan.java` — representasi data pesanan dan status pengirimannya.
  - `Kurir.java` — representasi data kurir.
  - `KatalogLinkedList.java` — pengelolaan katalog berbasis Linked List.
  - `KatalogBST.java` — pencarian dan pengurutan data katalog berbasis Binary Search Tree (BST).
- **Antrean, Riwayat & Jadwal**
  - `AntreanPesananQueue.java` — pemrosesan pesanan berurutan menggunakan Queue.
  - `RiwayatStack.java` — pencatatan riwayat atau aksi menggunakan Stack.
  - `JadwalKurirCircularList.java` — penjadwalan berputar kurir menggunakan Circular Linked List.
- **Modul Lanjutan, Penyimpanan CSV & Antarmuka**
  - Kelas struktur data lanjutan (graf/rute, rekursi/pencarian), manajemen file CSV, serta antarmuka GUI dan integrasi aplikasi.

## Pembagian Peran Tim

- **Sofia (`sofiaarizky`)**: model data, implementasi struktur data, dan logika inti aplikasi.
- **Vidya**: antarmuka Java Swing GUI, penyimpanan dan pembacaan CSV, serta integrasi alur aplikasi.