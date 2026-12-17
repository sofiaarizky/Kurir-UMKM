package uas.kurirumkm;

// Struktur data singly linked list dengan pointer head dan tail untuk mengelola katalog Produk
public class KatalogLinkedList {

    // Node yang menyimpan objek Produk dan referensi ke elemen berikutnya
    private static class Node {
        Produk data;
        Node next;

        Node(Produk data) {
            this.data = data;
            this.next = null;
        }
    }

    Node head; // Node pertama dalam katalog
    Node tail; // Node terakhir dalam katalog

    public KatalogLinkedList() {
        head = null;
        tail = null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    // Menyisipkan produk baru di bagian paling depan katalog
    public void insertDepan(Produk p) {
        Node baru = new Node(p);
        if (isEmpty()) {
            head = tail = baru;
            return;
        }
        baru.next = head;
        head = baru;
    }

    // Menyisipkan produk baru di bagian paling belakang katalog
    public void insertBelakang(Produk p) {
        Node baru = new Node(p);
        if (isEmpty()) {
            head = tail = baru;
            return;
        }
        tail.next = baru;
        tail = baru;
    }

    // Mencari produk berdasarkan SKU (tidak peka huruf besar/kecil); mengembalikan null jika tidak ada
    public Produk cariBySku(String sku) {
        Node bantu = head;
        while (bantu != null) {
            if (bantu.data.sku.equalsIgnoreCase(sku)) {
                return bantu.data;
            }
            bantu = bantu.next;
        }
        return null;
    }

    // Menghapus produk berdasarkan SKU; mengembalikan true jika berhasil dihapus
    public boolean hapusBySku(String sku) {
        if (isEmpty()) {
            return false;
        }

        // Kasus khusus: data yang dihapus berada di node paling depan (head)
        if (head.data.sku.equalsIgnoreCase(sku)) {
            head = head.next;
            if (head == null) {
                tail = null;
            }
            return true;
        }

        // Menelusuri node setelah head untuk mencari kecocokan SKU
        Node bantu = head;
        while (bantu.next != null) {
            if (bantu.next.data.sku.equalsIgnoreCase(sku)) {
                // Jika node yang dihapus adalah tail, geser tail ke node sebelumnya
                if (bantu.next == tail) {
                    tail = bantu;
                }
                bantu.next = bantu.next.next;
                return true;
            }
            bantu = bantu.next;
        }
        return false;
    }

    public void cetak() {
        if (isEmpty()) {
            System.out.println("Katalog kosong.");
            return;
        }
        Node bantu = head;
        while (bantu != null) {
            System.out.println("- " + bantu.data);
            bantu = bantu.next;
        }
    }
}