package org.example;

import java.io.*;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.ArrayList;

public class FileStorage {
    private static final Path DATA_DIR = Paths.get("data");
    private static final Path BARANG_FILE = DATA_DIR.resolve("barang_atk.csv");
    private static final Path HISTORY_FILE = DATA_DIR.resolve("riwayat_aktivitas.csv");

    public static void ensureDataFolder() {
        try {
            if (!Files.exists(DATA_DIR)) {
                Files.createDirectories(DATA_DIR);
            }
        } catch (IOException e) {
            System.err.println("Gagal membuat folder data: " + e.getMessage());
        }
    }

    public static ArrayList<BarangATK> loadBarang() {
        ensureDataFolder();
        ArrayList<BarangATK> list = new ArrayList<>();

        if (!Files.exists(BARANG_FILE)) {
            list = createDefaultBarang();
            saveBarang(list);
            return list;
        }

        try (BufferedReader reader = Files.newBufferedReader(BARANG_FILE, StandardCharsets.UTF_8)) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (isHeader && line.startsWith("kode,")) {
                    isHeader = false;
                    continue;
                }
                isHeader = false;
                String[] parts = line.split(",");
                if (parts.length >= 6) {
                    String kode = parts[0].trim();
                    String nama = parts[1].trim();
                    String kategori = parts[2].trim();
                    int harga = Integer.parseInt(parts[3].trim());
                    int stok = Integer.parseInt(parts[4].trim());
                    LocalDate tgl = LocalDate.parse(parts[5].trim());
                    list.add(new BarangATK(kode, nama, kategori, harga, stok, tgl));
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Gagal membaca barang_atk.csv: " + e.getMessage());
        }
        return list;
    }

    public static void saveBarang(ArrayList<BarangATK> list) {
        ensureDataFolder();
        try (BufferedWriter writer = Files.newBufferedWriter(BARANG_FILE, StandardCharsets.UTF_8)) {
            writer.write("kode,nama,kategori,harga,stok,tanggal_update");
            writer.newLine();
            for (BarangATK b : list) {
                writer.write(b.toCsvLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan barang_atk.csv: " + e.getMessage());
        }
    }

    public static ArrayList<RiwayatTransaksi> loadHistory() {
        ensureDataFolder();
        ArrayList<RiwayatTransaksi> history = new ArrayList<>();
        if (!Files.exists(HISTORY_FILE)) {
            return history;
        }

        try (BufferedReader reader = Files.newBufferedReader(HISTORY_FILE, StandardCharsets.UTF_8)) {
            String line;
            boolean isHeader = true;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                if (isHeader && line.startsWith("tanggal,")) {
                    isHeader = false;
                    continue;
                }
                isHeader = false;
                String[] parts = line.split(",", 5);
                if (parts.length >= 5) {
                    history.add(new RiwayatTransaksi(
                            LocalDate.parse(parts[0].trim()),
                            parts[1].trim(),
                            parts[2].trim(),
                            parts[3].trim(),
                            parts[4].trim()
                    ));
                }
            }
        } catch (IOException | RuntimeException e) {
            System.err.println("Gagal membaca riwayat_aktivitas.csv: " + e.getMessage());
        }
        return history;
    }

    public static void saveHistory(ArrayList<RiwayatTransaksi> history) {
        ensureDataFolder();
        try (BufferedWriter writer = Files.newBufferedWriter(HISTORY_FILE, StandardCharsets.UTF_8)) {
            writer.write("tanggal,aksi,kode_barang,nama_barang,keterangan");
            writer.newLine();
            for (RiwayatTransaksi r : history) {
                writer.write(r.toCsvLine());
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println("Gagal menyimpan riwayat_aktivitas.csv: " + e.getMessage());
        }
    }

    private static ArrayList<BarangATK> createDefaultBarang() {
        ArrayList<BarangATK> defaults = new ArrayList<>();
        LocalDate today = LocalDate.now();
        defaults.add(new BarangATK("ATK-001", "Pulpen Gel Hitam 0.5mm", "Alat Tulis", 4500, 120, today));
        defaults.add(new BarangATK("ATK-002", "Buku Tulis Sinar Dunia 58 Lbr", "Kertas & Buku", 6000, 85, today));
        defaults.add(new BarangATK("ATK-003", "Kertas HVS A4 80gsm (1 Rim)", "Kertas & Buku", 52000, 30, today));
        defaults.add(new BarangATK("ATK-004", "Stapler HD-10 + Isi", "Perlengkapan Kantor", 15000, 24, today));
        defaults.add(new BarangATK("ATK-005", "Map Plastik Kancing Folio", "Map & Penyimpanan", 3500, 0, today));
        return defaults;
    }
}
