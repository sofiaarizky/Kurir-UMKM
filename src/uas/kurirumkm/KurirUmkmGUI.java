package uas.kurirumkm;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

// Antarmuka utama (Java Swing) yang menghubungkan katalog, antrean pesanan, jadwal kurir, rute graf, rekursi, dan CSV
public class KurirUmkmGUI extends JFrame {

    private static final String FILE_PRODUK = "produk.csv";
    private static final String FILE_TRANSAKSI = "transaksi.csv";
    private static final String[] DAFTAR_KATEGORI = {
        "Makanan",
        "Minuman",
        "Kue & Roti",
        "Fashion",
        "Perlengkapan"
    };
    private static final String[] DAFTAR_TITIK = {
        "Gudang Utama",
        "Perempatan Melati",
        "Taman Anggrek",
        "Kafe Mawar",
        "Kost Cendana",
        "Pasar Kenanga",
        "Kampus Flamboyan",
        "Stasiun Dahlia"
    };

    // Palet Biru Muda & Pink Muda (Pastel Soft & Kontras Jelas)
    private static final Color BG_UTAMA = new Color(243, 248, 255);
    private static final Color BG_KARTU = Color.WHITE;
    private static final Color BIRU_MUDA = new Color(186, 224, 255);
    private static final Color BIRU_SOFT_BG = new Color(235, 245, 255);
    private static final Color BIRU_TUA_TEKS = new Color(30, 58, 95);
    private static final Color PINK_MUDA = new Color(255, 209, 226);
    private static final Color PINK_SOFT_BG = new Color(255, 241, 246);
    private static final Color PINK_TUA_TEKS = new Color(131, 36, 74);
    private static final Color GARIS_BIRU = new Color(179, 212, 245);
    private static final Color GARIS_PINK = new Color(244, 187, 210);

    // Instance struktur data dan modul logika utama aplikasi
    private KatalogLinkedList katalog = new KatalogLinkedList();
    private KatalogBST bst = new KatalogBST();
    private JadwalKurirCircularList jadwalKurir = new JadwalKurirCircularList();
    private RiwayatStack riwayat = new RiwayatStack();
    private AntreanPesananQueue antrean = new AntreanPesananQueue();
    private PetaGrafBerbobot peta;
    private KalkulatorRekursif rekursif = new KalkulatorRekursif();
    private List<Produk> daftarProduk = new ArrayList<>();
    private List<Pesanan> daftarTransaksi = new ArrayList<>();

    private DefaultTableModel modelProduk;
    private DefaultTableModel modelAntrean;
    private JComboBox<String> cmbSkuPesanan;
    private JComboBox<String> cmbTujuanPesanan;
    private JComboBox<String> cmbAsalRute;
    private JComboBox<String> cmbTujuanRute;
    private JTextField txtIdOrder;
    private JTextArea areaLog;
    private boolean sedangSinkronSku = false; // Mencegah loop event saat memperbarui teks SKU secara otomatis

    public KurirUmkmGUI() {
        siapkanData();

        setTitle("KurirUMKM — Pengelolaan Stok, Pesanan & Pengiriman");
        setSize(980, 670);
        setMinimumSize(new Dimension(880, 580));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(BG_UTAMA);
        root.setBorder(new EmptyBorder(12, 14, 12, 14));
        setContentPane(root);

        cmbSkuPesanan = buatOpsi(new String[]{}, GARIS_PINK);
        cmbSkuPesanan.setEditable(false);

        cmbTujuanPesanan = buatOpsi(DAFTAR_TITIK, GARIS_PINK);
        cmbTujuanPesanan.setEditable(true);

        root.add(panelHeader(), BorderLayout.NORTH);

        JPanel tengah = new JPanel(new BorderLayout(10, 10));
        tengah.setOpaque(false);
        tengah.add(panelKontrol(), BorderLayout.NORTH);
        tengah.add(panelTabel(), BorderLayout.CENTER);
        root.add(tengah, BorderLayout.CENTER);

        root.add(panelLog(), BorderLayout.SOUTH);

        refreshTabelProduk();
        refreshTabelAntrean();
        refreshOpsiSku();
        perbaruiIdPesananOtomatis();
    }

    // Memuat data awal dari CSV, mengisi struktur data antrean/katalog, serta menyusun graf rute
    private void siapkanData() {
        daftarProduk = CsvManager.bacaProduk(FILE_PRODUK);
        for (Produk p : daftarProduk) {
            katalog.insertBelakang(p);
            bst.insert(p);
        }

        daftarTransaksi = CsvManager.bacaTransaksi(FILE_TRANSAKSI);
        // Hanya pesanan berstatus MENUNGGU yang dimasukkan ke antrean aktif pengiriman
        for (Pesanan ps : daftarTransaksi) {
            if (ps.status != null && ps.status.trim().equalsIgnoreCase("MENUNGGU")) {
                antrean.enqueue(ps);
            }
        }

        jadwalKurir.tambahKurir(new Kurir("K-01", "Rama", "Pusat"));
        jadwalKurir.tambahKurir(new Kurir("K-02", "Nisa", "Utara"));
        jadwalKurir.tambahKurir(new Kurir("K-03", "Bima", "Selatan"));

        // Membangun graf tak berarah berisi titik lokasi dan bobot jarak antar-titik
        peta = new PetaGrafBerbobot(DAFTAR_TITIK, false);
        peta.addEdge("Gudang Utama", "Perempatan Melati", 2);
        peta.addEdge("Gudang Utama", "Pasar Kenanga", 4);
        peta.addEdge("Perempatan Melati", "Kafe Mawar", 4);
        peta.addEdge("Perempatan Melati", "Taman Anggrek", 2);
        peta.addEdge("Perempatan Melati", "Kampus Flamboyan", 5);
        peta.addEdge("Taman Anggrek", "Kost Cendana", 5);
        peta.addEdge("Taman Anggrek", "Pasar Kenanga", 3);
        peta.addEdge("Kafe Mawar", "Kampus Flamboyan", 2);
        peta.addEdge("Kafe Mawar", "Stasiun Dahlia", 6);
        peta.addEdge("Kost Cendana", "Stasiun Dahlia", 4);
        peta.addEdge("Pasar Kenanga", "Kampus Flamboyan", 3);
        peta.addEdge("Pasar Kenanga", "Kost Cendana", 6);
        peta.addEdge("Kampus Flamboyan", "Stasiun Dahlia", 3);
    }

    private JPanel panelHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, BIRU_MUDA, getWidth(), 0, PINK_MUDA);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS_BIRU, 1),
                new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel judul = new JLabel("KurirUMKM");
        judul.setFont(new Font("SansSerif", Font.BOLD, 19));
        judul.setForeground(BIRU_TUA_TEKS);

        JLabel sub = new JLabel("Pengelolaan Stok, Pesanan & Pengiriman Barang");
        sub.setFont(new Font("SansSerif", Font.BOLD, 12));
        sub.setForeground(PINK_TUA_TEKS);

        header.add(judul, BorderLayout.WEST);
        header.add(sub, BorderLayout.EAST);
        return header;
    }

    // Menyusun panel aksi utama: manajemen produk, antrean/undo pesanan, giliran kurir, rute & rekap CSV
    private JPanel panelKontrol() {
        JPanel wrap = new JPanel(new GridLayout(3, 1, 8, 8));
        wrap.setOpaque(false);

        // Baris 1: Katalog Produk (Tema Biru Muda)
        JPanel row1 = buatKartu(new GridBagLayout(), BG_KARTU, GARIS_BIRU);
        GridBagConstraints c1 = new GridBagConstraints();
        c1.insets = new Insets(2, 5, 2, 5);
        c1.fill = GridBagConstraints.HORIZONTAL;

        JTextField txtSkuProd = buatInput(8, GARIS_BIRU);
        JTextField txtNama = buatInput(14, GARIS_BIRU);
        JComboBox<String> cmbKategori = buatOpsi(DAFTAR_KATEGORI, GARIS_BIRU);
        cmbKategori.setEditable(true);
        JTextField txtStok = buatInput(5, GARIS_BIRU);
        JTextField txtHarga = buatInput(8, GARIS_BIRU);
        JButton btnTambahProd = buatTombol("+ Produk", BIRU_MUDA, BIRU_TUA_TEKS, GARIS_BIRU);
        JButton btnCariSku = buatTombol("Cari SKU", BIRU_SOFT_BG, BIRU_TUA_TEKS, GARIS_BIRU);

        // Menyesuaikan awalan SKU otomatis ketika kategori berubah atau saat mengetik kode SKU
        cmbKategori.addActionListener(e -> terapkanAwalanSku(cmbKategori, txtSkuProd, false));
        Component editorKat = cmbKategori.getEditor().getEditorComponent();
        if (editorKat != null) {
            editorKat.addKeyListener(new KeyAdapter() {
                @Override
                public void keyReleased(KeyEvent e) {
                    terapkanAwalanSku(cmbKategori, txtSkuProd, false);
                }
            });
        }
        txtSkuProd.addKeyListener(new KeyAdapter() {
            @Override
            public void keyReleased(KeyEvent e) {
                terapkanAwalanSku(cmbKategori, txtSkuProd, true);
            }
        });
        terapkanAwalanSku(cmbKategori, txtSkuProd, false);

        c1.gridy = 0;
        c1.gridx = 0; row1.add(buatLabel("SKU", BIRU_TUA_TEKS), c1);
        c1.gridx = 1; row1.add(buatLabel("Nama Produk", BIRU_TUA_TEKS), c1);
        c1.gridx = 2; row1.add(buatLabel("Kategori", BIRU_TUA_TEKS), c1);
        c1.gridx = 3; row1.add(buatLabel("Stok", BIRU_TUA_TEKS), c1);
        c1.gridx = 4; row1.add(buatLabel("Harga", BIRU_TUA_TEKS), c1);

        c1.gridy = 1;
        c1.gridx = 0; c1.weightx = 0; row1.add(txtSkuProd, c1);
        c1.gridx = 1; c1.weightx = 1.0; row1.add(txtNama, c1);
        c1.gridx = 2; c1.weightx = 0.5; row1.add(cmbKategori, c1);
        c1.gridx = 3; c1.weightx = 0; row1.add(txtStok, c1);
        c1.gridx = 4; c1.weightx = 0.4; row1.add(txtHarga, c1);

        JPanel aksi1 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        aksi1.setOpaque(false);
        aksi1.add(btnTambahProd);
        aksi1.add(btnCariSku);
        c1.gridx = 5; c1.weightx = 0; row1.add(aksi1, c1);

        // Validasi input lalu menambahkan produk ke list serta struktur KatalogLinkedList dan KatalogBST
        btnTambahProd.addActionListener(e -> {
            String sku = txtSkuProd.getText().trim().toUpperCase();
            String nama = txtNama.getText().trim();
            Object itemKat = cmbKategori.getEditor().getItem();
            String kat = itemKat != null ? itemKat.toString().trim() : "";
            String strStok = txtStok.getText().trim();
            String strHarga = txtHarga.getText().trim();

            String awalan = ambilAwalanKategori(kat);
            String bagianAngka = sku.startsWith(awalan) ? sku.substring(awalan.length()).trim() : sku;

            if (kat.isEmpty() || nama.isEmpty() || bagianAngka.isEmpty() || strStok.isEmpty() || strHarga.isEmpty()) {
                tulisLog("Lengkapi Kategori, angka SKU, Nama Produk, Stok, dan Harga terlebih dahulu.");
                return;
            }

            if (isSkuDuplikat(sku)) {
                tulisLog("SKU [" + sku + "] sudah terdaftar. Gunakan kode SKU yang berbeda.");
                return;
            }

            Integer stok = parseAngkaBulatPositif(strStok);
            Integer harga = parseAngkaBulatPositif(strHarga);
            if (stok == null || harga == null) {
                tulisLog("Stok dan Harga wajib diisi angka bulat positif (bukan minus, huruf, atau simbol).");
                return;
            }

            Produk p = new Produk(sku, nama, kat, stok, harga);
            daftarProduk.add(p);
            katalog.insertBelakang(p);
            bst.insert(p);
            refreshTabelProduk();
            refreshOpsiSku();
            tulisLog("Produk ditambah: " + p);
            txtNama.setText("");
            txtStok.setText("");
            txtHarga.setText("");
            terapkanAwalanSku(cmbKategori, txtSkuProd, false);
        });

        // Pencarian cepat produk berdasarkan SKU melalui struktur BST
        btnCariSku.addActionListener(e -> {
            String sku = txtSkuProd.getText().trim().toUpperCase();
            if (sku.isEmpty()) {
                tulisLog("Masukkan SKU terlebih dahulu sebelum mencari.");
                return;
            }
            Produk hasil = bst.search(sku);
            tulisLog(hasil != null ? "Ketemu: " + hasil : "SKU [" + sku + "] tidak ada.");
        });

        // Baris 2: Antrean Pesanan (Tema Pink Muda)
        JPanel row2 = buatKartu(new GridBagLayout(), BG_KARTU, GARIS_PINK);
        GridBagConstraints c2 = new GridBagConstraints();
        c2.insets = new Insets(2, 5, 2, 5);
        c2.fill = GridBagConstraints.HORIZONTAL;

        txtIdOrder = buatInput(8, GARIS_PINK);
        txtIdOrder.setEditable(false);
        txtIdOrder.setBackground(PINK_SOFT_BG);
        JTextField txtJml = buatInput(5, GARIS_PINK);
        JButton btnPesan = buatTombol("+ Pesanan", PINK_MUDA, PINK_TUA_TEKS, GARIS_PINK);
        JButton btnProses = buatTombol("Proses Pesanan", BIRU_MUDA, BIRU_TUA_TEKS, GARIS_BIRU);
        JButton btnUndo = buatTombol("Batalkan Aksi", PINK_SOFT_BG, PINK_TUA_TEKS, GARIS_PINK);

        c2.gridy = 0;
        c2.gridx = 0; row2.add(buatLabel("ID Pesanan", PINK_TUA_TEKS), c2);
        c2.gridx = 1; row2.add(buatLabel("Pilih SKU", PINK_TUA_TEKS), c2);
        c2.gridx = 2; row2.add(buatLabel("Jumlah", PINK_TUA_TEKS), c2);
        c2.gridx = 3; row2.add(buatLabel("Tujuan Pengiriman", PINK_TUA_TEKS), c2);

        c2.gridy = 1;
        c2.gridx = 0; c2.weightx = 0; row2.add(txtIdOrder, c2);
        c2.gridx = 1; c2.weightx = 0.3; row2.add(cmbSkuPesanan, c2);
        c2.gridx = 2; c2.weightx = 0; row2.add(txtJml, c2);
        c2.gridx = 3; c2.weightx = 1.0; row2.add(cmbTujuanPesanan, c2);

        JPanel aksi2 = new JPanel(new FlowLayout(FlowLayout.RIGHT, 5, 0));
        aksi2.setOpaque(false);
        aksi2.add(btnPesan);
        aksi2.add(btnProses);
        aksi2.add(btnUndo);
        c2.gridx = 4; c2.weightx = 0; row2.add(aksi2, c2);

        // Memotong stok produk, memasukkan pesanan ke queue (FIFO), dan mencatat aksi ke riwayat stack
        btnPesan.addActionListener(e -> {
            perbaruiIdPesananOtomatis();
            String id = txtIdOrder.getText().trim().toUpperCase();
            Object dipilihSku = cmbSkuPesanan.getSelectedItem();
            String sku = dipilihSku != null ? dipilihSku.toString().trim() : "";
            String strJml = txtJml.getText().trim();
            Object itemTujuan = cmbTujuanPesanan.getEditor().getItem();
            String tujuan = normalisasiTitik(itemTujuan != null ? itemTujuan.toString().trim() : "");

            if (id.isEmpty() || sku.isEmpty() || strJml.isEmpty() || tujuan.isEmpty()) {
                tulisLog("Semua kolom pesanan (ID Pesanan, SKU, Jumlah, Tujuan Pengiriman) wajib diisi.");
                return;
            }

            if (isIdPesananDuplikat(id)) {
                tulisLog("ID Pesanan [" + id + "] sudah digunakan. ID otomatis diperbarui.");
                perbaruiIdPesananOtomatis();
                return;
            }

            Integer jml = parseAngkaBulatPositif(strJml);
            if (jml == null) {
                tulisLog("Jumlah pesanan wajib diisi angka bulat positif (bukan minus, huruf, atau simbol).");
                return;
            }

            Produk p = katalog.cariBySku(sku);
            if (p == null || jml > p.stok) {
                tulisLog("Pesanan gagal diproses: SKU tidak tersedia atau stok tidak mencukupi.");
                return;
            }

            p.stok -= jml;
            Pesanan ps = new Pesanan(id, p.sku, p.nama, p.kategori, jml, p.harga, tujuan, "MENUNGGU");
            daftarTransaksi.add(ps);
            antrean.enqueue(ps);
            riwayat.push(new RiwayatStack.CatatanAksi("INPUT_PESANAN", "Tambah " + ps.idPesanan, ps, null));
            refreshTabelProduk();
            refreshTabelAntrean();
            perbaruiIdPesananOtomatis();
            tulisLog("Pesanan tercatat: " + ps);
            txtJml.setText("");
        });

        // Mengambil pesanan terdepan (dequeue), menetapkan kurir berikutnya, dan menghitung rute terpendek
        btnProses.addActionListener(e -> {
            Pesanan ps = antrean.dequeue();
            if (ps == null) {
                tulisLog("Tidak ada pesanan dalam antrean.");
                return;
            }
            String statusLama = ps.status;
            ps.status = "DIKIRIM";
            Kurir k = jadwalKurir.giliranBerikutnya();
            riwayat.push(new RiwayatStack.CatatanAksi("KIRIM_PESANAN", "Kirim " + ps.idPesanan, ps, statusLama));
            refreshTabelAntrean();

            String titikTujuan = normalisasiTitik(ps.tujuan);
            for (String titik : DAFTAR_TITIK) {
                if (titik.equalsIgnoreCase(titikTujuan)) {
                    cmbAsalRute.setSelectedItem("Gudang Utama");
                    cmbTujuanRute.setSelectedItem(titik);
                    break;
                }
            }

            String infoJalur = formatInfoJalur("Gudang Utama", titikTujuan);
            tulisLog("Pesanan dikirim: " + ps.idPesanan + " ke [" + titikTujuan + "] | Kurir: " + k + " | " + infoJalur);
        });

        // Membatalkan aksi terakhir (LIFO dari RiwayatStack): mengembalikan stok/status atau menarik kembali pengiriman
        btnUndo.addActionListener(e -> {
            RiwayatStack.CatatanAksi aksi = riwayat.pop();
            if (aksi == null) {
                tulisLog("Belum ada tindakan terakhir yang dapat dibatalkan.");
                return;
            }
            if (aksi.jenis.equals("INPUT_PESANAN") && aksi.pesanan != null) {
                Produk p = katalog.cariBySku(aksi.pesanan.sku);
                if (p != null) {
                    p.stok += aksi.pesanan.jumlah;
                }
                aksi.pesanan.status = "DIBATALKAN";
                tulisLog("Pembatalan input pesanan: " + aksi.pesanan.idPesanan);
            } else if (aksi.jenis.equals("KIRIM_PESANAN") && aksi.pesanan != null) {
                aksi.pesanan.status = aksi.statusLama != null ? aksi.statusLama : "MENUNGGU";
                antrean.enqueueDepan(aksi.pesanan);
                Kurir kKembali = jadwalKurir.giliranSebelumnya();
                tulisLog("Pembatalan pengiriman pesanan: " + aksi.pesanan.idPesanan
                        + " (kembali ke antrean terdepan | Giliran kurir kembali ke: "
                        + (kKembali != null ? kKembali.toString() : "-") + ")");
            }
            refreshTabelProduk();
            refreshTabelAntrean();
            perbaruiIdPesananOtomatis();
        });

        // Baris 3: Giliran Kurir, Jalur Pengiriman, Ringkasan & Simpan Data
        JPanel row3 = buatKartu(new BorderLayout(8, 0), BG_KARTU, GARIS_BIRU);

        JPanel kiriRute = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 2));
        kiriRute.setOpaque(false);
        JButton btnKurir = buatTombol("Giliran Kurir", BIRU_SOFT_BG, BIRU_TUA_TEKS, GARIS_BIRU);
        cmbAsalRute = buatOpsi(DAFTAR_TITIK, GARIS_BIRU);
        cmbTujuanRute = buatOpsi(DAFTAR_TITIK, GARIS_BIRU);
        cmbTujuanRute.setSelectedItem("Kafe Mawar");
        JButton btnDfs = buatTombol("Cari Jalur", BIRU_MUDA, BIRU_TUA_TEKS, GARIS_BIRU);

        kiriRute.add(btnKurir);
        kiriRute.add(buatLabel("Asal:", BIRU_TUA_TEKS));
        kiriRute.add(cmbAsalRute);
        kiriRute.add(buatLabel("Tujuan:", BIRU_TUA_TEKS));
        kiriRute.add(cmbTujuanRute);
        kiriRute.add(btnDfs);

        JPanel kananRekap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 2));
        kananRekap.setOpaque(false);
        JButton btnRekap = buatTombol("Ringkasan Data", PINK_SOFT_BG, PINK_TUA_TEKS, GARIS_PINK);
        JButton btnSimpan = buatTombol("Simpan Data", PINK_MUDA, PINK_TUA_TEKS, GARIS_PINK);
        kananRekap.add(btnRekap);
        kananRekap.add(btnSimpan);

        row3.add(kiriRute, BorderLayout.WEST);
        row3.add(kananRekap, BorderLayout.EAST);

        btnKurir.addActionListener(e -> {
            Kurir k = jadwalKurir.lihatGiliranBerikutnya();
            tulisLog("Giliran kurir berikutnya: " + (k != null ? k.toString() : "Belum tersedia"));
        });

        btnDfs.addActionListener(e -> {
            String asal = cmbAsalRute.getSelectedItem() != null ? cmbAsalRute.getSelectedItem().toString().trim() : "";
            String tujuan = cmbTujuanRute.getSelectedItem() != null ? cmbTujuanRute.getSelectedItem().toString().trim() : "";
            if (asal.isEmpty() || tujuan.isEmpty()) {
                tulisLog("Titik Asal dan Titik Tujuan wajib dipilih.");
                return;
            }
            if (asal.equalsIgnoreCase(tujuan)) {
                tulisLog("Titik Asal dan Titik Tujuan tidak boleh sama.");
                return;
            }
            tulisLog(formatInfoJalur(asal, tujuan));
        });

        // Menghitung total nilai pesanan dan total stok per kategori menggunakan KalkulatorRekursif
        btnRekap.addActionListener(e -> {
            int total = rekursif.totalNilaiPesanan(daftarTransaksi, 0);
            List<String> ringkasanStok = new ArrayList<>();
            for (String kat : DAFTAR_KATEGORI) {
                int stokKat = rekursif.totalStokKategori(daftarProduk, kat, 0);
                ringkasanStok.add(kat + ": " + stokKat);
            }
            tulisLog("Total Nilai Pesanan: Rp" + total + " | Stok -> " + String.join(" | ", ringkasanStok));
        });

        // Menyimpan perubahan produk dan transaksi secara permanen ke file CSV
        btnSimpan.addActionListener(e -> {
            CsvManager.simpanProduk(FILE_PRODUK, daftarProduk);
            CsvManager.simpanTransaksi(FILE_TRANSAKSI, daftarTransaksi);
            tulisLog("Data produk dan transaksi berhasil disimpan ke berkas CSV.");
        });

        wrap.add(row1);
        wrap.add(row2);
        wrap.add(row3);
        return wrap;
    }

    // Menyamakan penulisan nama titik dengan daftar baku jika cocok secara case-insensitive
    private String normalisasiTitik(String input) {
        if (input == null || input.trim().isEmpty()) {
            return "";
        }
        String bersih = input.trim();
        for (String titik : DAFTAR_TITIK) {
            if (titik.equalsIgnoreCase(bersih)) {
                return titik;
            }
        }
        return bersih;
    }

    // Mencari rute bobot terpendek via Dijkstra dan menyusun teks ringkasan jalur beserta jaraknya
    private String formatInfoJalur(String asal, String tujuan) {
        List<String> jalur = peta.cariJalurTerpendekDijkstra(asal, tujuan);
        if (jalur.isEmpty()) {
            return "Jalur dari " + asal + " menuju " + tujuan + " tidak ditemukan.";
        }
        int total = peta.hitungTotalBobot(jalur);
        return "Rute terpendek: " + String.join(" -> ", jalur) + " (" + total + " km)";
    }

    private void perbaruiIdPesananOtomatis() {
        if (txtIdOrder == null) {
            return;
        }
        txtIdOrder.setText(generateIdPesananBerikutnya());
    }

    // Menghasilkan ID pesanan berformat ORD-XXX berikutnya yang belum dipakai di daftar transaksi
    private String generateIdPesananBerikutnya() {
        int nomorTerbesar = 0;
        Pattern polaAngka = Pattern.compile("(\\d+)$");
        for (Pesanan ps : daftarTransaksi) {
            if (ps != null && ps.idPesanan != null) {
                Matcher cocok = polaAngka.matcher(ps.idPesanan.trim());
                if (cocok.find()) {
                    try {
                        int angka = Integer.parseInt(cocok.group(1));
                        if (angka > nomorTerbesar) {
                            nomorTerbesar = angka;
                        }
                    } catch (NumberFormatException ignored) {
                    }
                }
            }
        }
        String kandidat;
        do {
            nomorTerbesar++;
            kandidat = String.format("ORD-%03d", nomorTerbesar);
        } while (isIdPesananDuplikat(kandidat));
        return kandidat;
    }

    private boolean isSkuDuplikat(String sku) {
        if (sku == null || sku.isEmpty()) {
            return false;
        }
        if (katalog.cariBySku(sku) != null) {
            return true;
        }
        for (Produk p : daftarProduk) {
            if (p.sku != null && p.sku.equalsIgnoreCase(sku)) {
                return true;
            }
        }
        return false;
    }

    private boolean isIdPesananDuplikat(String idPesanan) {
        if (idPesanan == null || idPesanan.isEmpty()) {
            return false;
        }
        for (Pesanan ps : daftarTransaksi) {
            if (ps.idPesanan != null && ps.idPesanan.equalsIgnoreCase(idPesanan)) {
                return true;
            }
        }
        return false;
    }

    // Menjaga awalan kode SKU tetap sesuai kategori sambil mempertahankan bagian akhir/angka jika diminta
    private void terapkanAwalanSku(JComboBox<String> cmbKategori, JTextField txtSku, boolean pertahankanAkhiran) {
        if (sedangSinkronSku) {
            return;
        }
        sedangSinkronSku = true;
        try {
            Object item = cmbKategori.getEditor().getItem();
            String kat = item != null ? item.toString().trim() : "";
            String awalan = ambilAwalanKategori(kat);
            if (awalan.isEmpty()) {
                return;
            }

            String teksSaatIni = txtSku.getText().toUpperCase();
            String akhiran = "";
            if (pertahankanAkhiran) {
                if (teksSaatIni.startsWith(awalan)) {
                    akhiran = teksSaatIni.substring(awalan.length());
                } else {
                    int idxDash = teksSaatIni.indexOf('-');
                    if (idxDash >= 0 && idxDash + 1 < teksSaatIni.length()) {
                        akhiran = teksSaatIni.substring(idxDash + 1);
                    } else {
                        akhiran = teksSaatIni.replaceAll("[A-Z\\-]", "");
                    }
                }
            }

            String hasil = awalan + akhiran;
            if (!txtSku.getText().equals(hasil)) {
                txtSku.setText(hasil);
                txtSku.setCaretPosition(hasil.length());
            }
        } finally {
            sedangSinkronSku = false;
        }
    }

    // Memetakan nama kategori menjadi awalan SKU standar (atau 3 huruf pertama + '-' untuk kategori kustom)
    private String ambilAwalanKategori(String kategori) {
        if (kategori == null || kategori.trim().isEmpty()) {
            return "";
        }
        String bersih = kategori.trim().toLowerCase();
        if (bersih.equals("makanan")) {
            return "MKN-";
        }
        if (bersih.equals("minuman")) {
            return "MNM-";
        }
        if (bersih.equals("kue & roti") || bersih.equals("kue dan roti") || bersih.equals("kue")) {
            return "KUE-";
        }
        if (bersih.equals("fashion")) {
            return "FSH-";
        }
        if (bersih.equals("perlengkapan")) {
            return "PRL-";
        }

        String hurufSaja = kategori.toUpperCase().replaceAll("[^A-Z]", "");
        if (hurufSaja.isEmpty()) {
            return "";
        }
        int panjang = Math.min(3, hurufSaja.length());
        return hurufSaja.substring(0, panjang) + "-";
    }

    private Integer parseAngkaBulatPositif(String teks) {
        if (teks == null || !teks.matches("\\d+")) {
            return null;
        }
        try {
            int nilai = Integer.parseInt(teks);
            return nilai > 0 ? nilai : null;
        } catch (NumberFormatException ex) {
            return null;
        }
    }

    private JPanel panelTabel() {
        JPanel wrap = new JPanel(new GridLayout(1, 2, 10, 0));
        wrap.setOpaque(false);

        modelProduk = new DefaultTableModel(
                new Object[]{"SKU", "Nama Produk", "Stok", "Harga"}, 0);
        modelAntrean = new DefaultTableModel(
                new Object[]{"ID Pesanan", "SKU", "Jumlah", "Tujuan Pengiriman", "Status"}, 0);

        JTable tblProduk = new JTable(modelProduk);
        JTable tblAntrean = new JTable(modelAntrean);
        hiasTabel(tblProduk, BIRU_MUDA, BIRU_TUA_TEKS, BIRU_SOFT_BG);
        hiasTabel(tblAntrean, PINK_MUDA, PINK_TUA_TEKS, PINK_SOFT_BG);

        JPanel kartuProduk = buatKartu(new BorderLayout(6, 6), BG_KARTU, GARIS_BIRU);
        kartuProduk.add(buatJudulBagian("Katalog Produk", BIRU_TUA_TEKS), BorderLayout.NORTH);
        JScrollPane spProduk = new JScrollPane(tblProduk);
        spProduk.setBorder(BorderFactory.createLineBorder(GARIS_BIRU, 1));
        kartuProduk.add(spProduk, BorderLayout.CENTER);

        JPanel kartuAntrean = buatKartu(new BorderLayout(6, 6), BG_KARTU, GARIS_PINK);
        kartuAntrean.add(buatJudulBagian("Daftar & Status Pesanan", PINK_TUA_TEKS), BorderLayout.NORTH);
        JScrollPane spAntrean = new JScrollPane(tblAntrean);
        spAntrean.setBorder(BorderFactory.createLineBorder(GARIS_PINK, 1));
        kartuAntrean.add(spAntrean, BorderLayout.CENTER);

        wrap.add(kartuProduk);
        wrap.add(kartuAntrean);
        return wrap;
    }

    private void hiasTabel(JTable tabel, Color headerBg, Color headerFg, Color altRow) {
        tabel.setRowHeight(24);
        tabel.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tabel.setGridColor(new Color(235, 240, 248));
        tabel.setShowVerticalLines(false);
        tabel.setSelectionBackground(headerBg);
        tabel.setSelectionForeground(headerFg);

        JTableHeader th = tabel.getTableHeader();
        th.setReorderingAllowed(false);
        th.setBackground(headerBg);
        th.setForeground(headerFg);
        th.setFont(new Font("SansSerif", Font.BOLD, 12));
        th.setPreferredSize(new Dimension(0, 28));

        tabel.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : altRow);
                    c.setForeground(BIRU_TUA_TEKS);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        });
    }

    private JPanel panelLog() {
        JPanel panel = buatKartu(new BorderLayout(6, 6), BG_KARTU, GARIS_BIRU);
        panel.add(buatJudulBagian("Catatan Aktivitas & Informasi", BIRU_TUA_TEKS), BorderLayout.NORTH);

        areaLog = new JTextArea(6, 50);
        areaLog.setEditable(false);
        areaLog.setFont(new Font("Monospaced", Font.PLAIN, 12));
        areaLog.setBackground(new Color(250, 252, 255));
        areaLog.setForeground(BIRU_TUA_TEKS);
        areaLog.setBorder(new EmptyBorder(6, 8, 6, 8));

        JScrollPane sp = new JScrollPane(areaLog);
        sp.setBorder(BorderFactory.createLineBorder(GARIS_BIRU, 1));
        panel.add(sp, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buatKartu(java.awt.LayoutManager layout, Color bg, Color border) {
        JPanel p = new JPanel(layout);
        p.setBackground(bg);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 1),
                new EmptyBorder(8, 10, 8, 10)
        ));
        return p;
    }

    private JTextField buatInput(int cols, Color border) {
        JTextField tf = new JTextField(cols);
        tf.setFont(new Font("SansSerif", Font.PLAIN, 12));
        tf.setForeground(BIRU_TUA_TEKS);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 1),
                new EmptyBorder(4, 6, 4, 6)
        ));
        return tf;
    }

    private JComboBox<String> buatOpsi(String[] items, Color border) {
        JComboBox<String> cmb = new JComboBox<>(items);
        cmb.setFont(new Font("SansSerif", Font.PLAIN, 12));
        cmb.setForeground(BIRU_TUA_TEKS);
        cmb.setBackground(Color.WHITE);
        cmb.setBorder(BorderFactory.createLineBorder(border, 1));
        return cmb;
    }

    private JLabel buatLabel(String teks, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("SansSerif", Font.BOLD, 11));
        l.setForeground(warna);
        return l;
    }

    private JLabel buatJudulBagian(String teks, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font("SansSerif", Font.BOLD, 13));
        l.setForeground(warna);
        return l;
    }

    private JButton buatTombol(String teks, Color bg, Color fg, Color border) {
        JButton b = new JButton(teks);
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFont(new Font("SansSerif", Font.BOLD, 11));
        b.setFocusPainted(false);
        b.setOpaque(true);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(border, 1),
                new EmptyBorder(5, 10, 5, 10)
        ));
        return b;
    }

    private void refreshOpsiSku() {
        String sebelumnya = cmbSkuPesanan.getSelectedItem() != null
                ? cmbSkuPesanan.getSelectedItem().toString()
                : null;
        cmbSkuPesanan.removeAllItems();
        for (Produk p : daftarProduk) {
            cmbSkuPesanan.addItem(p.sku);
        }
        if (sebelumnya != null) {
            cmbSkuPesanan.setSelectedItem(sebelumnya);
        }
    }

    private void refreshTabelProduk() {
        modelProduk.setRowCount(0);
        for (Produk p : daftarProduk) {
            modelProduk.addRow(new Object[]{p.sku, p.nama, p.stok, p.harga});
        }
    }

    private void refreshTabelAntrean() {
        modelAntrean.setRowCount(0);
        for (Pesanan ps : daftarTransaksi) {
            modelAntrean.addRow(new Object[]{
                ps.idPesanan,
                ps.sku,
                ps.jumlah,
                ps.tujuan,
                ps.status != null ? ps.status.trim().toUpperCase() : ""
            });
        }
    }

    private void tulisLog(String pesan) {
        areaLog.append("• " + pesan + "\n");
        areaLog.setCaretPosition(areaLog.getDocument().getLength());
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new KurirUmkmGUI().setVisible(true));
    }
}