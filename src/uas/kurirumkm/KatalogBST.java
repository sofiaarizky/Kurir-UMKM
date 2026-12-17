package uas.kurirumkm;

// Binary Search Tree (BST) untuk menyimpan dan mencari data Produk berdasarkan kode SKU
public class KatalogBST {

    // Node pohon biner yang menyimpan data Produk serta pointer anak kiri dan kanan
    private static class Node {
        Produk data;
        Node left;
        Node right;

        Node(Produk data) {
            this.data = data;
            this.left = null;
            this.right = null;
        }
    }

    Node root; // Akar utama dari BST

    public KatalogBST() {
        root = null;
    }

    // Menyisipkan produk baru ke dalam BST berdasarkan urutan SKU
    public void insert(Produk p) {
        root = insertRec(root, p);
    }

    // Proses rekursif penyisipan: SKU lebih kecil ke kiri, lebih besar ke kanan, SKU sama menimpa data
    private Node insertRec(Node n, Produk p) {
        if (n == null) {
            return new Node(p);
        }
        int cmp = p.sku.compareToIgnoreCase(n.data.sku);
        if (cmp < 0) {
            n.left = insertRec(n.left, p);
        } else if (cmp > 0) {
            n.right = insertRec(n.right, p);
        } else {
            n.data = p;
        }
        return n;
    }

    // Mencari produk secara iteratif berdasarkan SKU; mengembalikan null jika tidak ditemukan
    public Produk search(String sku) {
        Node n = root;
        while (n != null) {
            int cmp = sku.compareToIgnoreCase(n.data.sku);
            if (cmp == 0) {
                return n.data;
            }
            if (cmp < 0) {
                n = n.left;
            } else {
                n = n.right;
            }
        }
        return null;
    }

    // Mengambil produk dengan SKU terkecil (node paling kiri pada BST)
    public Produk min() {
        if (root == null) {
            return null;
        }
        Node n = root;
        while (n.left != null) {
            n = n.left;
        }
        return n.data;
    }

    // Mengambil produk dengan SKU terbesar (node paling kanan pada BST)
    public Produk max() {
        if (root == null) {
            return null;
        }
        Node n = root;
        while (n.right != null) {
            n = n.right;
        }
        return n.data;
    }

    public void inorder() {
        if (root == null) {
            System.out.println("BST kosong.");
            return;
        }
        inorderRec(root);
    }

    // Traversal Inorder (Kiri - Akar - Kanan): menghasilkan urutan data sesuai SKU
    private void inorderRec(Node n) {
        if (n == null) {
            return;
        }
        inorderRec(n.left);
        System.out.println("- " + n.data);
        inorderRec(n.right);
    }

    public void preorder() {
        if (root == null) {
            System.out.println("BST kosong.");
            return;
        }
        preorderRec(root);
    }

    // Traversal Preorder (Akar - Kiri - Kanan)
    private void preorderRec(Node n) {
        if (n == null) {
            return;
        }
        System.out.println("- " + n.data);
        preorderRec(n.left);
        preorderRec(n.right);
    }

    public void postorder() {
        if (root == null) {
            System.out.println("BST kosong.");
            return;
        }
        postorderRec(root);
    }

    // Traversal Postorder (Kiri - Kanan - Akar)
    private void postorderRec(Node n) {
        if (n == null) {
            return;
        }
        postorderRec(n.left);
        postorderRec(n.right);
        System.out.println("- " + n.data);
    }

    // Menghitung total stok pada kategori tertentu dengan menelusuri seluruh node BST secara rekursif
    public int hitungStokKategoriBst(String kategori) {
        return hitungStokKategoriRec(root, kategori);
    }

    private int hitungStokKategoriRec(Node n, String kategori) {
        if (n == null) {
            return 0;
        }
        int tambah = n.data.kategori.equalsIgnoreCase(kategori) ? n.data.stok : 0;
        return tambah
                + hitungStokKategoriRec(n.left, kategori)
                + hitungStokKategoriRec(n.right, kategori);
    }
}