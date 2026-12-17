package uas.kurirumkm;

// Struktur data antrean pesanan berbasis linked list dengan pointer depan (front) dan belakang (rear)
public class AntreanPesananQueue {

    // Merepresentasikan satu elemen antrean yang menyimpan objek Pesanan dan referensi ke node berikutnya
    private static class Node {
        Pesanan data;
        Node next;

        Node(Pesanan data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node front; // Elemen terdepan antrean (yang akan diproses lebih dulu)
    private Node rear;  // Elemen paling belakang antrean (tempat masuk data baru)

    public AntreanPesananQueue() {
        front = null;
        rear = null;
    }

    public boolean isEmpty() {
        return front == null;
    }

    // Linked list dinamis tidak memiliki kapasitas tetap sehingga selalu mengembalikan false
    public boolean isFull() {
        return false;
    }

    // Menambahkan pesanan ke bagian belakang antrean (FIFO)
    public void enqueue(Pesanan x) {
        if (x == null) {
            return;
        }
        Node baru = new Node(x);
        if (isEmpty()) {
            front = rear = baru;
            return;
        }
        rear.next = baru;
        rear = baru;
    }

    // Menambahkan pesanan ke bagian depan antrean (berguna untuk kasus prioritas)
    public void enqueueDepan(Pesanan x) {
        if (x == null) {
            return;
        }
        Node baru = new Node(x);
        if (isEmpty()) {
            front = rear = baru;
            return;
        }
        baru.next = front;
        front = baru;
    }

    // Mengambil dan menghapus pesanan terdepan dari antrean
    public Pesanan dequeue() {
        if (isEmpty()) {
            return null;
        }
        Pesanan x = front.data;
        front = front.next;

        // Jika antrean menjadi kosong setelah dequeue, rear juga harus dikosongkan
        if (front == null) {
            rear = null;
        }
        return x;
    }

    // Melihat pesanan terdepan tanpa menghapusnya dari antrean
    public Pesanan peek() {
        if (isEmpty()) {
            return null;
        }
        return front.data;
    }

    public void clear() {
        front = rear = null;
    }

    public void print() {
        if (isEmpty()) {
            System.out.println("Antrean kosong.");
            return;
        }
        Node bantu = front;
        while (bantu != null) {
            System.out.println("- " + bantu.data);
            bantu = bantu.next;
        }
    }
}