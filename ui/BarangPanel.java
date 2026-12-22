package ui;

import dao.BarangDAO;
import dao.SupplierDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import model.Barang;
import model.Supplier;
import util.Theme;

public class BarangPanel extends JPanel {
    private JTable tblBarang;
    private JTextField txtCari;
    private BarangDAO barangDAO;
    private SupplierDAO supplierDAO;
    private DefaultTableModel tableModel;
    private boolean canManage;
    private Runnable onDataChanged;

    public BarangPanel(boolean canManage) {
        this(canManage, null);
    }

    public BarangPanel(boolean canManage, Runnable onDataChanged) {
        this.canManage = canManage;
        this.onDataChanged = onDataChanged;
        this.barangDAO = new BarangDAO();
        this.supplierDAO = new SupplierDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        Theme.halaman(this);

        JPanel topPanel = Theme.kartu(new BorderLayout(10, 10));
        JPanel searchPanel = Theme.panel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        txtCari = Theme.inputField(20);
        JButton btnCari = Theme.tombol("Cari", true);
        JButton btnReset = Theme.tombol("Reset", false);

        btnCari.addActionListener(e -> cariBarang(txtCari.getText().trim()));
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            loadData();
        });

        searchPanel.add(Theme.label("Cari Barang:", 13, true, Theme.TEKS));
        searchPanel.add(txtCari);
        searchPanel.add(btnCari);
        searchPanel.add(btnReset);
        topPanel.add(searchPanel, BorderLayout.WEST);

        if (canManage) {
            JPanel actionPanel = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
            JButton btnTambah = Theme.tombol("Tambah", true);
            JButton btnEdit = Theme.tombol("Edit", false);
            JButton btnHapus = Theme.tombolBahaya("Hapus");

            btnTambah.addActionListener(e -> tambahBarang());
            btnEdit.addActionListener(e -> editBarang());
            btnHapus.addActionListener(e -> hapusBarang());

            actionPanel.add(btnTambah);
            actionPanel.add(btnEdit);
            actionPanel.add(btnHapus);
            topPanel.add(actionPanel, BorderLayout.EAST);
        }

        String[] kolom = {"ID", "Kode Barang", "Nama Barang", "Supplier", "Satuan", "Stok", "Stok Minimum", "Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblBarang = new JTable(tableModel);
        Theme.styleTable(tblBarang);
        aturLebarKolom();
        tblBarang.getColumnModel().getColumn(7).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value == null ? "" : value.toString();
                setHorizontalAlignment(SwingConstants.CENTER);
                setFont(getFont().deriveFont(Font.BOLD));
                if (!isSelected) {
                    if ("KOSONG".equals(status)) {
                        c.setForeground(Theme.MERAH);
                        c.setBackground(Theme.MERAH_BG);
                    } else if ("MENIPIS".equals(status)) {
                        c.setForeground(Theme.AMBER);
                        c.setBackground(Theme.AMBER_BG);
                    } else {
                        c.setForeground(Theme.HIJAU);
                        c.setBackground(Theme.HIJAU_BG);
                    }
                }
                return c;
            }
        });

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(tblBarang), BorderLayout.CENTER);
    }

    private void aturLebarKolom() {
        int[] lebar = {45, 95, 210, 190, 70, 60, 105, 90};
        for (int i = 0; i < lebar.length; i++) {
            tblBarang.getColumnModel().getColumn(i).setPreferredWidth(lebar[i]);
        }
        tblBarang.getColumnModel().getColumn(0).setMaxWidth(60);
    }

    private JComboBox<Supplier> buatComboSupplier(Supplier terpilih) {
        JComboBox<Supplier> combo = new JComboBox<>();
        combo.addItem(new Supplier(0, "- Tanpa Supplier -", "", ""));
        List<Supplier> daftar = supplierDAO.getAll();
        for (Supplier s : daftar) {
            combo.addItem(s);
            if (terpilih != null && s.getIdSupplier() == terpilih.getIdSupplier()) {
                combo.setSelectedItem(s);
            }
        }
        return combo;
    }

    private Supplier ambilSupplierDariCombo(JComboBox<Supplier> combo) {
        Supplier dipilih = (Supplier) combo.getSelectedItem();
        if (dipilih == null || dipilih.getIdSupplier() <= 0) {
            return null;
        }
        return dipilih;
    }

    private void tampilkan(List<Barang> list) {
        tableModel.setRowCount(0);
        for (Barang b : list) {
            tableModel.addRow(new Object[]{
                b.getIdBarang(),
                b.getKodeBarang(),
                b.getNamaBarang(),
                b.getNamaSupplier(),
                b.getSatuan(),
                b.getStok(),
                b.getStokMinimum(),
                b.getStatusStok()
            });
        }
    }

    public void loadData() {
        tampilkan(barangDAO.getAll());
    }

    public void cariBarang(String keyword) {
        tampilkan(barangDAO.cari(keyword));
    }

    public void tambahBarang() {
        String kodeOtomatis = barangDAO.generateKodeBarang();
        JTextField fKode = Theme.inputField(15);
        fKode.setText(kodeOtomatis);
        fKode.setEditable(false);
        fKode.setBackground(Theme.LATAR);
        fKode.setForeground(Theme.REDUP);
        JTextField fNama = Theme.inputField(15);
        JComboBox<Supplier> cmbSupplier = buatComboSupplier(null);
        JTextField fSatuan = Theme.inputField(15);
        JTextField fStok = Theme.inputField(15);
        JTextField fMin = Theme.inputField(15);

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("Kode Barang (Otomatis):"));
        form.add(fKode);
        form.add(new JLabel("Nama Barang:"));
        form.add(fNama);
        form.add(new JLabel("Supplier:"));
        form.add(cmbSupplier);
        form.add(new JLabel("Satuan:"));
        form.add(fSatuan);
        form.add(new JLabel("Stok Awal:"));
        form.add(fStok);
        form.add(new JLabel("Stok Minimum:"));
        form.add(fMin);

        int res = JOptionPane.showConfirmDialog(this, form, "Tambah Data Barang", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                String nama = fNama.getText().trim();
                String satuan = fSatuan.getText().trim();
                if (nama.isEmpty() || satuan.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nama barang dan satuan tidak boleh kosong!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                Barang b = new Barang(
                        0,
                        kodeOtomatis,
                        nama,
                        satuan,
                        Integer.parseInt(fStok.getText().trim()),
                        Integer.parseInt(fMin.getText().trim()),
                        ambilSupplierDariCombo(cmbSupplier)
                );
                if (b.getStok() < 0 || b.getStokMinimum() < 0) {
                    JOptionPane.showMessageDialog(this, "Stok tidak boleh di bawah 0!", "Error", JOptionPane.ERROR_MESSAGE);
                } else if (barangDAO.insert(b)) {
                    loadData();
                    if (onDataChanged != null) onDataChanged.run();
                    JOptionPane.showMessageDialog(this, "Barang berhasil ditambahkan dengan kode " + kodeOtomatis + ".");
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menyimpan barang.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Stok harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void editBarang() {
        int row = tblBarang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang pada tabel terlebih dahulu.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        Barang b = barangDAO.getById(id);
        if (b == null) return;

        JTextField fKode = Theme.inputField(15);
        fKode.setText(b.getKodeBarang());
        fKode.setEditable(false);
        fKode.setBackground(Theme.LATAR);
        fKode.setForeground(Theme.REDUP);
        JTextField fNama = Theme.inputField(15);
        fNama.setText(b.getNamaBarang());
        JComboBox<Supplier> cmbSupplier = buatComboSupplier(b.getSupplier());
        JTextField fSatuan = Theme.inputField(15);
        fSatuan.setText(b.getSatuan());
        JTextField fStok = Theme.inputField(15);
        fStok.setText(String.valueOf(b.getStok()));
        JTextField fMin = Theme.inputField(15);
        fMin.setText(String.valueOf(b.getStokMinimum()));

        JPanel form = new JPanel(new GridLayout(6, 2, 8, 8));
        form.add(new JLabel("Kode Barang:"));
        form.add(fKode);
        form.add(new JLabel("Nama Barang:"));
        form.add(fNama);
        form.add(new JLabel("Supplier:"));
        form.add(cmbSupplier);
        form.add(new JLabel("Satuan:"));
        form.add(fSatuan);
        form.add(new JLabel("Stok:"));
        form.add(fStok);
        form.add(new JLabel("Stok Minimum:"));
        form.add(fMin);

        int res = JOptionPane.showConfirmDialog(this, form, "Edit Data Barang", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            try {
                String nama = fNama.getText().trim();
                String satuan = fSatuan.getText().trim();
                if (nama.isEmpty() || satuan.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Nama barang dan satuan tidak boleh kosong!", "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                b.setNamaBarang(nama);
                b.setSupplier(ambilSupplierDariCombo(cmbSupplier));
                b.setSatuan(satuan);
                b.setStok(Integer.parseInt(fStok.getText().trim()));
                b.setStokMinimum(Integer.parseInt(fMin.getText().trim()));

                if (b.getStok() < 0 || b.getStokMinimum() < 0) {
                    JOptionPane.showMessageDialog(this, "Stok tidak boleh di bawah 0!", "Error", JOptionPane.ERROR_MESSAGE);
                } else if (barangDAO.update(b)) {
                    loadData();
                    if (onDataChanged != null) onDataChanged.run();
                    JOptionPane.showMessageDialog(this, "Barang berhasil diperbarui.");
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal memperbarui barang.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Stok harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void hapusBarang() {
        int row = tblBarang.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih barang yang akan dihapus.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus barang terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (barangDAO.delete(id)) {
                loadData();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Barang berhasil dihapus.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus barang (mungkin terhubung ke transaksi).", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
