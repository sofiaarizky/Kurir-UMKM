package uas.kurirumkm;

// Struktur data stack (LIFO) untuk menyimpan riwayat aksi pesanan dan mendukung proses undo
public class RiwayatStack {

    // Menyimpan detail aksi yang dilakukan beserta snapshot pesanan dan status sebelumnya untuk undo
    public static class CatatanAksi {
        String jenis;
        String keterangan;
        Pesanan pesanan;
        String statusLama;

        public CatatanAksi(String jenis, String keterangan, Pesanan pesanan, String statusLama) {
            this.jenis = jenis;
            this.keterangan = keterangan;
            this.pesanan = pesanan;
            this.statusLama = statusLama;
        }

        @Override
        public String toString() {
            return "[" + jenis + "] " + keterangan;
        }
    }

    // Node linked list yang menyimpan objek CatatanAksi dan menunjuk ke elemen di bawahnya pada stack
    private static class Node {
        CatatanAksi data;
        Node next;

        Node(CatatanAksi data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node top; // Elemen teratas stack (aksi paling terakhir dicatat)

    public RiwayatStack() {
        top = null;
    }

    public boolean isEmpty() {
        return top == null;
    }

    // Stack berbasis linked list tidak memiliki kapasitas tetap sehingga selalu mengembalikan false
    public boolean isFull() {
        return false;
    }

    // Menambahkan catatan aksi baru ke puncak stack (LIFO)
    public void push(CatatanAksi x) {
        Node baru = new Node(x);
        baru.next = top;
        top = baru;
    }

    // Mengambil dan menghapus catatan aksi paling atas dari stack; mengembalikan null jika kosong
    public CatatanAksi pop() {
        if (isEmpty()) {
            return null;
        }
        CatatanAksi x = top.data;
        top = top.next;
        return x;
    }

    // Melihat catatan aksi teratas tanpa menghapusnya dari stack
    public CatatanAksi peek() {
        if (isEmpty()) {
            return null;
        }
        return top.data;
    }

    public void clear() {
        top = null;
    }

    public void print() {
        if (isEmpty()) {
            System.out.println("Riwayat kosong.");
            return;
        }
        Node bantu = top;
        while (bantu != null) {
            System.out.println("- " + bantu.data);
            bantu = bantu.next;
        }
    }
}