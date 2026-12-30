# TokoATKUAP - Sistem Manajemen Inventaris Toko ATK (UAP Pemrograman Lanjut)

Aplikasi desktop berbasis **Java Swing** untuk mengelola inventaris **Toko ATK Mitra Karya**, mengimplementasikan materi Modul 1 s.d. Modul 6.

## Fitur Utama
1. **Dashboard Utama** — Menampilkan ringkasan total jenis barang, total unit stok, estimasi nilai stok, dan barang habis.
2. **List Data Barang (`JTable`)** — Dilengkapi fitur **Searching** dan **Sorting** (`Comparator`) berdasarkan kode, nama, harga, dan stok.
3. **Form Input / Edit Barang (CRUD)** — Tambah dan ubah data barang dengan validasi input kosong, angka bulat tidak negatif, dan cek kode duplikat (`try-catch` & `JOptionPane`).
4. **Laporan & History Aktivitas** — Mencatat otomatis setiap aksi `TAMBAH`, `UPDATE`, dan `HAPUS` lengkap dengan tanggal (`LocalDate`).
5. **Persistensi Data CSV** — Seluruh data barang disimpan di `data/barang_atk.csv` dan riwayat aktivitas di `data/riwayat_aktivitas.csv` sehingga data tetap ada saat aplikasi ditutup dan dibuka kembali.

## Cara Menjalankan
```bash
mkdir -p out
javac -d out src/main/java/org/example/*.java
java -cp out org.example.TokoATKUAPApp
```

## Struktur Branch Git yang Disarankan
- `main` — versi stabil final
- `feature-model-storage` — `BarangATK.java`, `RiwayatTransaksi.java`, `FileStorage.java`
- `feature-dashboard-list` — Halaman Dashboard & List Data (Search + Sort)
- `feature-crud-laporan` — Halaman Form Input/Edit & Laporan History
