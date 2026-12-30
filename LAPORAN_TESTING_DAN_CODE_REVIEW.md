# Laporan Unit Testing Manual & Code Review — UAP Pemrograman Lanjut

**Tema Program:** Sistem Manajemen Inventaris Toko ATK Mitra Karya  
**Anggota Kelompok:**
1. [Agung Fitra Ari] — [202110370311246]
2. [Alji Afrian] — [202110370311201]

---

## 1. Hasil Unit Testing Manual (Tanpa Framework)

| No | Fitur yang Diuji | Skenario Pengujian | Input Data | Hasil yang Diharapkan | Hasil Pengujian | Status |
| :--- | :--- | :--- | :--- | :--- | :--- | :--- |
| 1 | Create (Valid) | Tambah barang ATK baru melalui form | `ATK-006`, `Spidol Whiteboard`, `Alat Tulis`, `8500`, `40` | Data muncul di tabel, tercatat di `barang_atk.csv` & riwayat `TAMBAH` | Sesuai | LULUS |
| 2 | Validasi Input Kosong | Klik Simpan saat field kosong | Kode dikosongkan | Muncul popup peringatan `JOptionPane` dan data tidak tersimpan | Sesuai | LULUS |
| 3 | Validasi Angka (`try-catch`) | Isi harga dengan huruf | Harga: `abc` | Muncul peringatan "Harga dan stok harus berupa angka bulat!" | Sesuai | LULUS |
| 4 | Read & Searching | Cari barang dengan kata kunci | `Pulpen` | Tabel hanya menampilkan barang yang mengandung `Pulpen` | Sesuai | LULUS |
| 5 | Sorting (`Comparator`) | Urutkan berdasarkan Harga Termurah | Pilih `Harga Termurah` | Tabel tersusun urut dari harga terkecil ke terbesar | Sesuai | LULUS |
| 6 | Update | Edit stok barang terpilih | Pilih `ATK-006`, ubah stok ke `25` | Baris di tabel & CSV berubah, muncul riwayat `UPDATE` | Sesuai | LULUS |
| 7 | Delete | Hapus barang terpilih dengan konfirmasi | Pilih `ATK-006`, klik Ya | Barang terhapus dari tabel & CSV, muncul riwayat `HAPUS` | Sesuai | LULUS |
| 8 | Persistensi Data | Tutup lalu buka ulang aplikasi | Restart aplikasi | Seluruh perubahan data & riwayat tetap tampil utuh | Sesuai | LULUS |

---

## 2. Hasil Code Review

| No | Lokasi File / Method | Temuan / Masalah | Solusi & Perbaikan |
| :--- | :--- | :--- | :--- |
| 1 | `TokoATKUAPApp.java` (`refreshBarangTable`) | Sebelumnya pencampuran pencarian dan pengurutan belum dipisah dengan jelas | Menggunakan `ArrayList` sementara untuk filter kata kunci lalu mengurutkannya dengan `Comparator` |
| 2 | `FileStorage.java` (`loadBarang`) | Berpotensi `NullPointerException` / error jika file CSV belum ada saat pertama kali dijalankan | Menambahkan pengecekan `Files.exists(BARANG_FILE)`, membuat data default otomatis, dan membungkus pembacaan dengan `try-catch` |
| 3 | `TokoATKUAPApp.java` (`handleSave`) | Sebelumnya input koma `,` pada nama barang dapat merusak format kolom CSV | Menambahkan `escapeCsv()` pada model `BarangATK` dan `RiwayatTransaksi` untuk mengganti koma dengan spasi |
