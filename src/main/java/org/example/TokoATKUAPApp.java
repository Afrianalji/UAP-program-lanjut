package org.example;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Locale;

public class TokoATKUAPApp extends JFrame {

    private static final Color PRIMARY_NAVY = new Color(24, 49, 83);
    private static final Color SIDEBAR_DARK = new Color(18, 36, 61);
    private static final Color ACCENT_BLUE = new Color(41, 128, 185);
    private static final Color SUCCESS_GREEN = new Color(39, 174, 96);
    private static final Color WARNING_AMBER = new Color(230, 126, 34);
    private static final Color DANGER_RED = new Color(192, 57, 43);
    private static final Color BG_LIGHT = new Color(244, 246, 249);
    private static final Color CARD_WHITE = Color.WHITE;

    private final NumberFormat rupiahFormat = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);

    private ArrayList<BarangATK> daftarBarang;
    private ArrayList<RiwayatTransaksi> daftarRiwayat;

    private JLabel statJenisLabel;
    private JLabel statStokLabel;
    private JLabel statNilaiLabel;
    private JLabel statHabisLabel;

    private DefaultTableModel barangTableModel;
    private JTable barangTable;
    private JTextField searchField;
    private JComboBox<String> sortCombo;

    private JLabel formTitleLabel;
    private JTextField kodeField;
    private JTextField namaField;
    private JComboBox<String> kategoriCombo;
    private JTextField hargaField;
    private JTextField stokField;
    private JButton saveButton;
    private String editingKodeAsal = null;

    private DefaultTableModel historyTableModel;
    private JLabel laporanRingkasanLabel;

    public TokoATKUAPApp() {
        daftarBarang = FileStorage.loadBarang();
        daftarRiwayat = FileStorage.loadHistory();

        setTitle("Sistem Inventaris Toko ATK Mitra Karya (UAP Proglan)");
        setSize(1020, 640);
        setMinimumSize(new Dimension(900, 560));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        add(createSidebar(), BorderLayout.WEST);

        contentPanel.setBackground(BG_LIGHT);
        contentPanel.add(createDashboardPage(), "DASHBOARD");
        contentPanel.add(createListDataPage(), "LIST");
        contentPanel.add(createFormPage(), "FORM");
        contentPanel.add(createLaporanPage(), "LAPORAN");
        add(contentPanel, BorderLayout.CENTER);

        refreshAllViews();
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_DARK);
        sidebar.setPreferredSize(new Dimension(220, 0));
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(new EmptyBorder(24, 16, 24, 16));

        JLabel brand = new JLabel("TOKO ATK");
        brand.setFont(new Font("SansSerif", Font.BOLD, 22));
        brand.setForeground(Color.WHITE);
        brand.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel subBrand = new JLabel("Mitra Karya - Inventaris");
        subBrand.setFont(new Font("SansSerif", Font.PLAIN, 12));
        subBrand.setForeground(new Color(180, 200, 225));
        subBrand.setAlignmentX(Component.LEFT_ALIGNMENT);

        sidebar.add(brand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 4)));
        sidebar.add(subBrand);
        sidebar.add(Box.createRigidArea(new Dimension(0, 28)));

        sidebar.add(createNavButton("Dashboard", ACCENT_BLUE, () -> showPage("DASHBOARD")));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createNavButton("List Data Barang", PRIMARY_NAVY, () -> showPage("LIST")));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createNavButton("Input / Edit Barang", SUCCESS_GREEN, () -> {
            resetForm();
            showPage("FORM");
        }));
        sidebar.add(Box.createRigidArea(new Dimension(0, 10)));
        sidebar.add(createNavButton("Laporan & History", WARNING_AMBER, () -> showPage("LAPORAN")));

        sidebar.add(Box.createVerticalGlue());

        JLabel footerInfo = new JLabel("<html><font color='#9FB3C8'>Data tersimpan di:<br>data/barang_atk.csv</font></html>");
        footerInfo.setFont(new Font("SansSerif", Font.PLAIN, 11));
        footerInfo.setAlignmentX(Component.LEFT_ALIGNMENT);
        sidebar.add(footerInfo);

        return sidebar;
    }

    private JButton createNavButton(String text, Color bg, Runnable action) {
        JButton btn = createStyledButton(text, bg);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.addActionListener(e -> action.run());
        return btn;
    }

    private JPanel createDashboardPage() {
        JPanel page = new JPanel(new BorderLayout(0, 20));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(24, 28, 24, 28));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel("Dashboard Utama");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(PRIMARY_NAVY);
        JLabel dateLabel = new JLabel("Tanggal: " + LocalDate.now());
        dateLabel.setFont(new Font("SansSerif", Font.PLAIN, 13));
        dateLabel.setForeground(new Color(90, 105, 125));
        header.add(title, BorderLayout.WEST);
        header.add(dateLabel, BorderLayout.EAST);

        JPanel statsGrid = new JPanel(new GridLayout(2, 2, 16, 16));
        statsGrid.setOpaque(false);

        statJenisLabel = new JLabel("0");
        statStokLabel = new JLabel("0");
        statNilaiLabel = new JLabel("Rp 0");
        statHabisLabel = new JLabel("0");

        statsGrid.add(createStatCard("Total Jenis Barang", statJenisLabel, ACCENT_BLUE));
        statsGrid.add(createStatCard("Total Unit Stok", statStokLabel, SUCCESS_GREEN));
        statsGrid.add(createStatCard("Estimasi Nilai Stok", statNilaiLabel, PRIMARY_NAVY));
        statsGrid.add(createStatCard("Barang Stok Habis", statHabisLabel, DANGER_RED));

        JPanel infoCard = new JPanel(new BorderLayout(0, 8));
        infoCard.setBackground(CARD_WHITE);
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                new EmptyBorder(16, 20, 16, 20)
        ));
        JLabel infoTitle = new JLabel("Panduan Cepat Menu");
        infoTitle.setFont(new Font("SansSerif", Font.BOLD, 15));
        infoTitle.setForeground(PRIMARY_NAVY);
        JTextArea infoBody = new JTextArea(
                "1. List Data Barang : Lihat tabel inventaris, cari barang, urutkan (sorting), edit, atau hapus data.\n" +
                "2. Input / Edit Barang : Tambah barang ATK baru atau perbarui data yang sudah ada.\n" +
                "3. Laporan & History : Lihat riwayat perubahan data dan ringkasan stok secara otomatis.\n" +
                "4. Persistensi File : Setiap perubahan langsung disimpan ke file CSV sehingga data tidak hilang saat aplikasi ditutup."
        );
        infoBody.setEditable(false);
        infoBody.setOpaque(false);
        infoBody.setFont(new Font("SansSerif", Font.PLAIN, 13));
        infoBody.setLineWrap(true);
        infoBody.setWrapStyleWord(true);
        infoCard.add(infoTitle, BorderLayout.NORTH);
        infoCard.add(infoBody, BorderLayout.CENTER);

        page.add(header, BorderLayout.NORTH);
        page.add(statsGrid, BorderLayout.CENTER);
        page.add(infoCard, BorderLayout.SOUTH);
        return page;
    }

    private JPanel createStatCard(String labelText, JLabel valueLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(0, 8));
        card.setBackground(CARD_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 5, 0, 0, accent),
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(220, 226, 235)),
                        new EmptyBorder(18, 20, 18, 20)
                )
        ));
        JLabel title = new JLabel(labelText);
        title.setFont(new Font("SansSerif", Font.BOLD, 13));
        title.setForeground(new Color(100, 115, 135));

        valueLabel.setFont(new Font("SansSerif", Font.BOLD, 24));
        valueLabel.setForeground(PRIMARY_NAVY);

        card.add(title, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createListDataPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("List Data Barang ATK");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(PRIMARY_NAVY);

        JPanel controlBar = new JPanel(new BorderLayout(10, 0));
        controlBar.setBackground(CARD_WHITE);
        controlBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setOpaque(false);
        searchPanel.add(new JLabel("Cari:"));
        searchField = new JTextField(16);
        JButton searchBtn = createStyledButton("Cari", PRIMARY_NAVY);
        JButton resetBtn = createStyledButton("Reset", new Color(127, 140, 141));
        searchBtn.addActionListener(e -> refreshBarangTable());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            sortCombo.setSelectedIndex(0);
            refreshBarangTable();
        });
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(resetBtn);

        JPanel sortPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        sortPanel.setOpaque(false);
        sortPanel.add(new JLabel("Urutkan:"));
        sortCombo = new JComboBox<>(new String[]{
                "Kode (A-Z)", "Nama (A-Z)", "Harga Termurah", "Harga Termahal", "Stok Terendah", "Stok Tertinggi"
        });
        sortCombo.addActionListener(e -> refreshBarangTable());
        sortPanel.add(sortCombo);

        controlBar.add(searchPanel, BorderLayout.WEST);
        controlBar.add(sortPanel, BorderLayout.EAST);

        JPanel topGroup = new JPanel(new BorderLayout(0, 10));
        topGroup.setOpaque(false);
        topGroup.add(title, BorderLayout.NORTH);
        topGroup.add(controlBar, BorderLayout.SOUTH);

        String[] cols = {"Kode", "Nama Barang", "Kategori", "Harga (Rp)", "Stok", "Status", "Update Terakhir"};
        barangTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        barangTable = new JTable(barangTableModel);
        styleTable(barangTable);

        JScrollPane scrollPane = new JScrollPane(barangTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 235)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        JPanel actionBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        actionBar.setOpaque(false);
        JButton addBtn = createStyledButton("+ Tambah Barang", SUCCESS_GREEN);
        JButton editBtn = createStyledButton("Edit Terpilih", WARNING_AMBER);
        JButton deleteBtn = createStyledButton("Hapus Terpilih", DANGER_RED);

        addBtn.addActionListener(e -> {
            resetForm();
            showPage("FORM");
        });
        editBtn.addActionListener(e -> openEditSelected());
        deleteBtn.addActionListener(e -> deleteSelected());

        actionBar.add(addBtn);
        actionBar.add(editBtn);
        actionBar.add(deleteBtn);

        page.add(topGroup, BorderLayout.NORTH);
        page.add(scrollPane, BorderLayout.CENTER);
        page.add(actionBar, BorderLayout.SOUTH);
        return page;
    }

    private JPanel createFormPage() {
        JPanel wrapper = new JPanel(new GridBagLayout());
        wrapper.setBackground(BG_LIGHT);
        wrapper.setBorder(new EmptyBorder(20, 24, 20, 24));

        JPanel card = new JPanel(new BorderLayout(0, 18));
        card.setBackground(CARD_WHITE);
        card.setPreferredSize(new Dimension(560, 420));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                new EmptyBorder(24, 28, 24, 28)
        ));

        formTitleLabel = new JLabel("Tambah Barang ATK Baru");
        formTitleLabel.setFont(new Font("SansSerif", Font.BOLD, 18));
        formTitleLabel.setForeground(PRIMARY_NAVY);

        JPanel fields = new JPanel(new GridLayout(5, 2, 12, 14));
        fields.setOpaque(false);

        kodeField = new JTextField();
        namaField = new JTextField();
        kategoriCombo = new JComboBox<>(new String[]{
                "Alat Tulis", "Kertas & Buku", "Perlengkapan Kantor", "Perekat & Pemotong", "Map & Penyimpanan"
        });
        hargaField = new JTextField();
        stokField = new JTextField();

        fields.add(createFormLabel("Kode Barang ATK :"));
        fields.add(kodeField);
        fields.add(createFormLabel("Nama Barang :"));
        fields.add(namaField);
        fields.add(createFormLabel("Kategori :"));
        fields.add(kategoriCombo);
        fields.add(createFormLabel("Harga Satuan (Rp) :"));
        fields.add(hargaField);
        fields.add(createFormLabel("Jumlah Stok :"));
        fields.add(stokField);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttons.setOpaque(false);
        JButton cancelBtn = createStyledButton("Batal / Kembali", new Color(127, 140, 141));
        saveButton = createStyledButton("Simpan Data", SUCCESS_GREEN);

        cancelBtn.addActionListener(e -> {
            resetForm();
            showPage("LIST");
        });
        saveButton.addActionListener(e -> handleSave());

        buttons.add(cancelBtn);
        buttons.add(saveButton);

        card.add(formTitleLabel, BorderLayout.NORTH);
        card.add(fields, BorderLayout.CENTER);
        card.add(buttons, BorderLayout.SOUTH);

        wrapper.add(card);
        return wrapper;
    }

    private JPanel createLaporanPage() {
        JPanel page = new JPanel(new BorderLayout(0, 14));
        page.setBackground(BG_LIGHT);
        page.setBorder(new EmptyBorder(20, 24, 20, 24));

        JLabel title = new JLabel("Laporan Ringkasan & History Aktivitas");
        title.setFont(new Font("SansSerif", Font.BOLD, 20));
        title.setForeground(PRIMARY_NAVY);

        laporanRingkasanLabel = new JLabel();
        laporanRingkasanLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        laporanRingkasanLabel.setForeground(new Color(44, 62, 80));

        JPanel summaryBar = new JPanel(new BorderLayout());
        summaryBar.setBackground(CARD_WHITE);
        summaryBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 226, 235)),
                new EmptyBorder(12, 16, 12, 16)
        ));
        summaryBar.add(laporanRingkasanLabel, BorderLayout.WEST);

        JPanel topGroup = new JPanel(new BorderLayout(0, 10));
        topGroup.setOpaque(false);
        topGroup.add(title, BorderLayout.NORTH);
        topGroup.add(summaryBar, BorderLayout.SOUTH);

        String[] cols = {"Tanggal", "Aksi", "Kode", "Nama Barang", "Keterangan"};
        historyTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        JTable historyTable = new JTable(historyTableModel);
        styleTable(historyTable);

        JScrollPane scrollPane = new JScrollPane(historyTable);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 226, 235)));
        scrollPane.getViewport().setBackground(Color.WHITE);

        page.add(topGroup, BorderLayout.NORTH);
        page.add(scrollPane, BorderLayout.CENTER);
        return page;
    }

    private void handleSave() {
        String kode = kodeField.getText().trim();
        String nama = namaField.getText().trim();
        String kategori = (String) kategoriCombo.getSelectedItem();
        String hargaText = hargaField.getText().trim();
        String stokText = stokField.getText().trim();

        if (kode.isEmpty() || nama.isEmpty() || hargaText.isEmpty() || stokText.isEmpty()) {
            showWarning("Semua field wajib diisi!");
            return;
        }

        int harga;
        int stok;
        try {
            harga = Integer.parseInt(hargaText);
            stok = Integer.parseInt(stokText);
            if (harga < 0 || stok < 0) {
                showWarning("Harga dan stok tidak boleh negatif!");
                return;
            }
        } catch (NumberFormatException ex) {
            showWarning("Harga dan stok harus berupa angka bulat!");
            return;
        }

        LocalDate today = LocalDate.now();
        // Membedakan mode tambah baru dengan mode edit berdasarkan editingKodeAsal
        if (editingKodeAsal == null) {
            if (findByKode(kode) != null) {
                showWarning("Kode barang '" + kode + "' sudah terdaftar!");
                return;
            }
            daftarBarang.add(new BarangATK(kode, nama, kategori, harga, stok, today));
            addHistory("TAMBAH", kode, nama, "Stok awal: " + stok + " | Harga: Rp" + harga);
            JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan dan disimpan ke CSV.");
        } else {
            BarangATK target = findByKode(editingKodeAsal);
            if (target == null) return;
            if (!editingKodeAsal.equalsIgnoreCase(kode) && findByKode(kode) != null) {
                showWarning("Kode barang '" + kode + "' sudah dipakai barang lain!");
                return;
            }
            target.setKode(kode);
            target.setNama(nama);
            target.setKategori(kategori);
            target.setHarga(harga);
            target.setStok(stok);
            target.setTanggalUpdate(today);
            addHistory("UPDATE", kode, nama, "Update stok: " + stok + " | Harga: Rp" + harga);
            JOptionPane.showMessageDialog(this, "Data barang berhasil diperbarui dan disimpan ke CSV.");
        }

        FileStorage.saveBarang(daftarBarang);
        resetForm();
        refreshAllViews();
        showPage("LIST");
    }

    private void openEditSelected() {
        int row = barangTable.getSelectedRow();
        if (row == -1) {
            showWarning("Pilih baris barang terlebih dahulu pada tabel!");
            return;
        }
        String kode = barangTableModel.getValueAt(row, 0).toString();
        BarangATK barang = findByKode(kode);
        if (barang == null) return;

        editingKodeAsal = barang.getKode();
        formTitleLabel.setText("Edit Data Barang ATK");
        saveButton.setText("Update Data");

        kodeField.setText(barang.getKode());
        namaField.setText(barang.getNama());
        kategoriCombo.setSelectedItem(barang.getKategori());
        hargaField.setText(String.valueOf(barang.getHarga()));
        stokField.setText(String.valueOf(barang.getStok()));
        showPage("FORM");
    }

    private void deleteSelected() {
        int row = barangTable.getSelectedRow();
        if (row == -1) {
            showWarning("Pilih baris barang yang ingin dihapus!");
            return;
        }
        String kode = barangTableModel.getValueAt(row, 0).toString();
        BarangATK barang = findByKode(kode);
        if (barang == null) return;

        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Yakin ingin menghapus \"" + barang.getNama() + "\"?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION
        );
        if (confirm == JOptionPane.YES_OPTION) {
            daftarBarang.remove(barang);
            addHistory("HAPUS", barang.getKode(), barang.getNama(), "Barang dihapus dari inventaris");
            FileStorage.saveBarang(daftarBarang);
            refreshAllViews();
        }
    }

    private void refreshAllViews() {
        refreshDashboard();
        refreshBarangTable();
        refreshLaporan();
    }

    private void refreshDashboard() {
        int totalJenis = daftarBarang.size();
        int totalStok = 0;
        long totalNilai = 0;
        int habis = 0;

        for (BarangATK b : daftarBarang) {
            totalStok += b.getStok();
            totalNilai += (long) b.getHarga() * b.getStok();
            if (b.getStok() == 0) habis++;
        }

        statJenisLabel.setText(String.valueOf(totalJenis));
        statStokLabel.setText(String.valueOf(totalStok));
        statNilaiLabel.setText(rupiahFormat.format(totalNilai));
        statHabisLabel.setText(String.valueOf(habis));
    }

    private void refreshBarangTable() {
        String keyword = searchField != null ? searchField.getText().trim().toLowerCase() : "";
        ArrayList<BarangATK> filtered = new ArrayList<>();
        for (BarangATK b : daftarBarang) {
            if (keyword.isEmpty()
                    || b.getKode().toLowerCase().contains(keyword)
                    || b.getNama().toLowerCase().contains(keyword)
                    || b.getKategori().toLowerCase().contains(keyword)) {
                filtered.add(b);
            }
        }

        int sortIndex = sortCombo != null ? sortCombo.getSelectedIndex() : 0;
        switch (sortIndex) {
            case 1 -> filtered.sort(Comparator.comparing(BarangATK::getNama, String.CASE_INSENSITIVE_ORDER));
            case 2 -> filtered.sort(Comparator.comparingInt(BarangATK::getHarga));
            case 3 -> filtered.sort(Comparator.comparingInt(BarangATK::getHarga).reversed());
            case 4 -> filtered.sort(Comparator.comparingInt(BarangATK::getStok));
            case 5 -> filtered.sort(Comparator.comparingInt(BarangATK::getStok).reversed());
            default -> filtered.sort(Comparator.comparing(BarangATK::getKode, String.CASE_INSENSITIVE_ORDER));
        }

        barangTableModel.setRowCount(0);
        for (BarangATK b : filtered) {
            barangTableModel.addRow(new Object[]{
                    b.getKode(), b.getNama(), b.getKategori(), b.getHarga(), b.getStok(), b.getStatus(), b.getTanggalUpdate()
            });
        }
    }

    private void refreshLaporan() {
        historyTableModel.setRowCount(0);
        for (int i = daftarRiwayat.size() - 1; i >= 0; i--) {
            RiwayatTransaksi r = daftarRiwayat.get(i);
            historyTableModel.addRow(new Object[]{
                    r.getTanggal(), r.getAksi(), r.getKodeBarang(), r.getNamaBarang(), r.getKeterangan()
            });
        }
        laporanRingkasanLabel.setText(
                "Total Aktivitas Tercatat: " + daftarRiwayat.size() + " | Total Jenis Barang Saat Ini: " + daftarBarang.size()
        );
    }

    private void addHistory(String aksi, String kode, String nama, String keterangan) {
        daftarRiwayat.add(new RiwayatTransaksi(LocalDate.now(), aksi, kode, nama, keterangan));
        FileStorage.saveHistory(daftarRiwayat);
    }

    private BarangATK findByKode(String kode) {
        for (BarangATK b : daftarBarang) {
            if (b.getKode().equalsIgnoreCase(kode)) {
                return b;
            }
        }
        return null;
    }

    private void resetForm() {
        editingKodeAsal = null;
        formTitleLabel.setText("Tambah Barang ATK Baru");
        saveButton.setText("Simpan Data");
        kodeField.setText("");
        namaField.setText("");
        kategoriCombo.setSelectedIndex(0);
        hargaField.setText("");
        stokField.setText("");
    }

    private void showPage(String name) {
        refreshAllViews();
        cardLayout.show(contentPanel, name);
    }

    private void styleTable(JTable table) {
        table.setRowHeight(30);
        table.setFont(new Font("SansSerif", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setSelectionBackground(new Color(214, 234, 248));
        table.setGridColor(new Color(230, 235, 240));
        table.setShowVerticalLines(false);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("SansSerif", Font.BOLD, 12));
        header.setBackground(PRIMARY_NAVY);
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 34));

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
    }

    private JLabel createFormLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("SansSerif", Font.BOLD, 13));
        label.setForeground(new Color(44, 62, 80));
        return label;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getModel().isPressed() ? bgColor.darker() : bgColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), 10, 10));
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("SansSerif", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setOpaque(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setBorder(new EmptyBorder(8, 14, 8, 14));
        return button;
    }

    private void showWarning(String message) {
        JOptionPane.showMessageDialog(this, message, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new TokoATKUAPApp().setVisible(true));
    }
}
