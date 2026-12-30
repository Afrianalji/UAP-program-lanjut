package org.example;

import java.time.LocalDate;

public class BarangATK {
    private String kode;
    private String nama;
    private String kategori;
    private int harga;
    private int stok;
    private LocalDate tanggalUpdate;

    public BarangATK(String kode, String nama, String kategori, int harga, int stok, LocalDate tanggalUpdate) {
        this.kode = kode;
        this.nama = nama;
        this.kategori = kategori;
        this.harga = harga;
        this.stok = stok;
        this.tanggalUpdate = tanggalUpdate;
    }

    public String getKode() {
        return kode;
    }

    public void setKode(String kode) {
        this.kode = kode;
    }

    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public String getKategori() {
        return kategori;
    }

    public void setKategori(String kategori) {
        this.kategori = kategori;
    }

    public int getHarga() {
        return harga;
    }

    public void setHarga(int harga) {
        this.harga = harga;
    }

    public int getStok() {
        return stok;
    }

    public void setStok(int stok) {
        this.stok = stok;
    }

    public LocalDate getTanggalUpdate() {
        return tanggalUpdate;
    }

    public void setTanggalUpdate(LocalDate tanggalUpdate) {
        this.tanggalUpdate = tanggalUpdate;
    }

    public String getStatus() {
        return stok > 0 ? "Tersedia" : "Habis";
    }

    public String toCsvLine() {
        return String.join(",",
                escapeCsv(kode),
                escapeCsv(nama),
                escapeCsv(kategori),
                String.valueOf(harga),
                String.valueOf(stok),
                tanggalUpdate.toString());
    }

    private String escapeCsv(String value) {
        return value.replace(",", " ");
    }
}
