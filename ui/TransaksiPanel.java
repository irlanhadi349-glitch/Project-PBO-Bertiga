package ui;

import dao.BarangDAO;
import dao.TransaksiDAO;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.*;
import util.Theme;

public class TransaksiPanel extends JPanel {
    private JComboBox<Barang> cmbBarang;
    private JTextField txtSupplier;
    private JTextField txtJumlah;
    private JTextField txtKeterangan;
    private JTable tblRiwayat;
    private DefaultTableModel tableModel;
    private TransaksiDAO transaksiDAO;
    private BarangDAO barangDAO;
    private User user;
    private Runnable onStokChanged;
    private boolean sedangMuatCombo;

    public TransaksiPanel(User user, Runnable onStokChanged) {
        this.user = user;
        this.onStokChanged = onStokChanged;
        this.transaksiDAO = new TransaksiDAO();
        this.barangDAO = new BarangDAO();
        initComponents();
        muatCombo();
        loadRiwayat();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        Theme.halaman(this);

        JPanel formCard = Theme.kartu(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        cmbBarang = new JComboBox<>();
        txtSupplier = Theme.inputField(16);
        txtSupplier.setEditable(false);
        txtSupplier.setBackground(Theme.LATAR);
        txtSupplier.setForeground(Theme.REDUP);
        txtSupplier.setToolTipText("Supplier mengikuti Data Barang dan hanya dapat diubah di menu Data Barang");
        cmbBarang.addActionListener(e -> {
            if (!sedangMuatCombo) {
                perbaruiTampilanSupplier();
            }
        });
        txtJumlah = Theme.inputField(10);
        txtKeterangan = Theme.inputField(16);

        gbc.gridx = 0; gbc.gridy = 0;
        formCard.add(Theme.label("Barang:", 13, true, Theme.TEKS), gbc);
        gbc.gridx = 1;
        formCard.add(cmbBarang, gbc);

        gbc.gridx = 2;
        formCard.add(Theme.label("Supplier (dari Data Barang):", 13, true, Theme.TEKS), gbc);
        gbc.gridx = 3;
        formCard.add(txtSupplier, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        formCard.add(Theme.label("Jumlah:", 13, true, Theme.TEKS), gbc);
        gbc.gridx = 1;
        formCard.add(txtJumlah, gbc);

        gbc.gridx = 2;
        formCard.add(Theme.label("Keterangan:", 13, true, Theme.TEKS), gbc);
        gbc.gridx = 3;
        formCard.add(txtKeterangan, gbc);

        JPanel btnPanel = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnRefresh = Theme.tombol("Segarkan Data", false);
        JButton btnMasuk = Theme.tombolWarna("Catat Barang Masuk", Theme.HIJAU, Theme.PUTIH);
        JButton btnKeluar = Theme.tombolWarna("Catat Barang Keluar", Theme.AMBER, Theme.PUTIH);

        btnRefresh.addActionListener(e -> {
            muatCombo();
            loadRiwayat();
        });
        btnMasuk.addActionListener(e -> catatBarangMasuk());
        btnKeluar.addActionListener(e -> catatBarangKeluar());

        btnPanel.add(btnRefresh);
        btnPanel.add(btnMasuk);
        btnPanel.add(btnKeluar);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
        formCard.add(btnPanel, gbc);

        String[] kolom = {"ID", "Tanggal", "Jenis", "Barang", "Jumlah", "Supplier", "Petugas", "Keterangan"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblRiwayat = new JTable(tableModel);
        Theme.styleTable(tblRiwayat);

        add(formCard, BorderLayout.NORTH);
        add(new JScrollPane(tblRiwayat), BorderLayout.CENTER);
    }

    public void muatCombo() {
        Barang sebelumnya = (Barang) cmbBarang.getSelectedItem();
        int idSebelumnya = sebelumnya != null ? sebelumnya.getIdBarang() : -1;

        sedangMuatCombo = true;
        try {
            cmbBarang.removeAllItems();
            for (Barang b : barangDAO.getAll()) {
                cmbBarang.addItem(b);
                if (b.getIdBarang() == idSebelumnya) {
                    cmbBarang.setSelectedItem(b);
                }
            }
        } finally {
            sedangMuatCombo = false;
        }
        perbaruiTampilanSupplier();
    }

    private void perbaruiTampilanSupplier() {
        Barang pilihan = (Barang) cmbBarang.getSelectedItem();
        if (pilihan == null || pilihan.getSupplier() == null) {
            txtSupplier.setText("- Belum ada supplier -");
            txtSupplier.setForeground(Theme.REDUP);
        } else {
            txtSupplier.setText(pilihan.getNamaSupplier());
            txtSupplier.setForeground(Theme.TEKS);
        }
    }

    private Barang ambilBarangTerbaru() {
        Barang pilihan = (Barang) cmbBarang.getSelectedItem();
        if (pilihan == null) {
            return null;
        }
        return barangDAO.getById(pilihan.getIdBarang());
    }

    public void catatBarangMasuk() {
        Barang barang = ambilBarangTerbaru();
        if (barang == null) {
            JOptionPane.showMessageDialog(this, "Pilih barang terlebih dahulu.");
            return;
        }
        Supplier supplier = barang.getSupplier();
        if (supplier == null) {
            JOptionPane.showMessageDialog(
                    this,
                    "Barang ini belum memiliki supplier.\nSilakan atur supplier terlebih dahulu di menu Data Barang.",
                    "Supplier Belum Diatur",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0.");
                return;
            }
            TransaksiMasuk tm = new TransaksiMasuk(0, new Date(), jumlah, txtKeterangan.getText().trim(), barang, user, supplier);
            if (transaksiDAO.simpanTransaksi(tm)) {
                txtJumlah.setText("");
                txtKeterangan.setText("");
                muatCombo();
                loadRiwayat();
                if (onStokChanged != null) onStokChanged.run();
                JOptionPane.showMessageDialog(this, "Barang masuk berhasil dicatat.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menyimpan transaksi barang masuk.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void catatBarangKeluar() {
        Barang barang = ambilBarangTerbaru();
        if (barang == null) {
            JOptionPane.showMessageDialog(this, "Pilih barang terlebih dahulu.");
            return;
        }
        try {
            int jumlah = Integer.parseInt(txtJumlah.getText().trim());
            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0.");
                return;
            }
            if (barang.isStokKosong()) {
                JOptionPane.showMessageDialog(this, "Transaksi ditolak: Stok barang sedang KOSONG!", "Stok Kosong", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (jumlah > barang.getStok()) {
                JOptionPane.showMessageDialog(this, "Transaksi ditolak: Stok tidak cukup! (Tersedia: " + barang.getStok() + ")", "Stok Tidak Cukup", JOptionPane.WARNING_MESSAGE);
                return;
            }
            TransaksiKeluar tk = new TransaksiKeluar(0, new Date(), jumlah, txtKeterangan.getText().trim(), barang, user);
            if (transaksiDAO.simpanTransaksi(tk)) {
                txtJumlah.setText("");
                txtKeterangan.setText("");
                muatCombo();
                loadRiwayat();
                if (onStokChanged != null) onStokChanged.run();
                JOptionPane.showMessageDialog(this, "Barang keluar berhasil dicatat.");
            } else {
                JOptionPane.showMessageDialog(this, "Transaksi ditolak atau gagal disimpan.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Jumlah harus berupa angka!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    public void loadRiwayat() {
        tableModel.setRowCount(0);
        SimpleDateFormat sdf = new SimpleDateFormat("dd-MM-yyyy HH:mm");
        List<Transaksi> list = transaksiDAO.getRiwayat();
        for (Transaksi t : list) {
            String namaSupplier = "-";
            if (t instanceof TransaksiMasuk && ((TransaksiMasuk) t).getSupplier() != null) {
                namaSupplier = ((TransaksiMasuk) t).getSupplier().getNamaSupplier();
            }
            tableModel.addRow(new Object[]{
                t.getIdTransaksi(),
                sdf.format(t.getTanggal()),
                t.getJenis(),
                t.getBarang() != null ? t.getBarang().getNamaBarang() : "-",
                t.getJumlah(),
                namaSupplier,
                t.getUser() != null ? t.getUser().getNama() : "-",
                t.getKeterangan()
            });
        }
    }
}
