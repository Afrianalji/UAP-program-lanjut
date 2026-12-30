package org.example;

import java.time.LocalDate;

public class RiwayatTransaksi {
    private LocalDate tanggal;
    private String aksi;
    private String kodeBarang;
    private String namaBarang;
    private String keterangan;

    public RiwayatTransaksi(LocalDate tanggal, String aksi, String kodeBarang, String namaBarang, String keterangan) {
        this.tanggal = tanggal;
        this.aksi = aksi;
        this.kodeBarang = kodeBarang;
        this.namaBarang = namaBarang;
        this.keterangan = keterangan;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getAksi() {
        return aksi;
    }

    public String getKodeBarang() {
        return kodeBarang;
    }

    public String getNamaBarang() {
        return namaBarang;
    }

    public String getKeterangan() {
        return keterangan;
    }

    public String toCsvLine() {
        return String.join(",",
                tanggal.toString(),
                aksi.replace(",", " "),
                kodeBarang.replace(",", " "),
                namaBarang.replace(",", " "),
                keterangan.replace(",", " "));
    }
}
