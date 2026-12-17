package uas.kurirumkm;

// Mengelola giliran tugas kurir secara melingkar (circular linked list) agar rotasi kembali ke awal otomatis
public class JadwalKurirCircularList {

    // Node sirkular yang menyimpan data Kurir dan menunjuk ke kurir berikutnya
    private static class Node {
        Kurir data;
        Node next;

        Node(Kurir data) {
            this.data = data;
            this.next = null;
        }
    }

    private Node head;    // Awal daftar kurir
    private Node tail;    // Akhir daftar kurir (next-nya mengarah kembali ke head)
    private Node pointer; // Penunjuk posisi giliran kurir saat ini/berikutnya

    public JadwalKurirCircularList() {
        head = null;
        tail = null;
        pointer = null;
    }

    public boolean isEmpty() {
        return head == null;
    }

    // Menambahkan kurir baru ke akhir daftar dan menjaga sambungan melingkar tail -> head
    public void tambahKurir(Kurir kurir) {
        if (kurir == null) {
            return;
        }
        Node baru = new Node(kurir);
        if (isEmpty()) {
            head = tail = pointer = baru;
            baru.next = baru; // Menunjuk ke diri sendiri karena hanya ada satu node
            return;
        }
        tail.next = baru;
        baru.next = head;
        tail = baru;
    }

    // Hanya mengintip siapa kurir berikutnya tanpa menggeser giliran
    public Kurir lihatGiliranBerikutnya() {
        if (isEmpty()) {
            return null;
        }
        if (pointer == null) {
            pointer = head;
        }
        return pointer.data;
    }

    // Menetapkan kurir yang bertugas dan menggeser pointer ke kurir berikutnya
    public Kurir giliranBerikutnya() {
        if (isEmpty()) {
            return null;
        }
        if (pointer == null) {
            pointer = head;
        }
        Kurir bertugas = pointer.data;
        pointer = pointer.next;
        return bertugas;
    }

    // Menarik giliran kembali satu langkah jika pengiriman dibatalkan (undo)
    public Kurir giliranSebelumnya() {
        if (isEmpty()) {
            return null;
        }
        if (pointer == null) {
            pointer = head;
        }
        // Karena tidak ada pointer prev, telusuri melingkar dari head hingga node sebelum pointer
        Node bantu = head;
        while (bantu.next != pointer) {
            bantu = bantu.next;
        }
        pointer = bantu;
        return pointer.data;
    }
}