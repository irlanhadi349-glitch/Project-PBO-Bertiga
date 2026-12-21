package ui;

import dao.SupplierDAO;
import java.awt.*;
import java.util.List;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import model.Supplier;
import util.Theme;

public class SupplierPanel extends JPanel {
    private JTable tblSupplier;
    private SupplierDAO supplierDAO;
    private DefaultTableModel tableModel;
    private Runnable onDataChanged;

    public SupplierPanel() {
        this(null);
    }

    public SupplierPanel(Runnable onDataChanged) {
        this.onDataChanged = onDataChanged;
        this.supplierDAO = new SupplierDAO();
        initComponents();
        loadData();
    }

    private void initComponents() {
        setLayout(new BorderLayout(12, 12));
        Theme.halaman(this);

        JPanel topPanel = Theme.kartu(new BorderLayout());
        topPanel.add(Theme.label("Manajemen Data Supplier", 15, true, Theme.SLATE), BorderLayout.WEST);

        JPanel actionPanel = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        JButton btnTambah = Theme.tombol("Tambah", true);
        JButton btnEdit = Theme.tombol("Edit", false);
        JButton btnHapus = Theme.tombolBahaya("Hapus");

        btnTambah.addActionListener(e -> tambahSupplier());
        btnEdit.addActionListener(e -> editSupplier());
        btnHapus.addActionListener(e -> hapusSupplier());

        actionPanel.add(btnTambah);
        actionPanel.add(btnEdit);
        actionPanel.add(btnHapus);
        topPanel.add(actionPanel, BorderLayout.EAST);

        String[] kolom = {"ID", "Nama Supplier", "Alamat", "No. Telepon"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tblSupplier = new JTable(tableModel);
        Theme.styleTable(tblSupplier);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(tblSupplier), BorderLayout.CENTER);
    }

    public void loadData() {
        tableModel.setRowCount(0);
        List<Supplier> list = supplierDAO.getAll();
        for (Supplier s : list) {
            tableModel.addRow(new Object[]{
                s.getIdSupplier(),
                s.getNamaSupplier(),
                s.getAlamat(),
                s.getNoTelp()
            });
        }
    }

    public void tambahSupplier() {
        JTextField fNama = Theme.inputField(18);
        JTextField fAlamat = Theme.inputField(18);
        JTextField fTelp = Theme.inputField(18);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Nama Supplier:"));
        form.add(fNama);
        form.add(new JLabel("Alamat:"));
        form.add(fAlamat);
        form.add(new JLabel("No. Telepon:"));
        form.add(fTelp);

        int res = JOptionPane.showConfirmDialog(this, form, "Tambah Supplier", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            Supplier s = new Supplier(0, fNama.getText().trim(), fAlamat.getText().trim(), fTelp.getText().trim());
            if (supplierDAO.insert(s)) {
                loadData();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Supplier berhasil ditambahkan.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menambah supplier.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void editSupplier() {
        int row = tblSupplier.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih supplier terlebih dahulu.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        Supplier s = supplierDAO.getById(id);
        if (s == null) return;

        JTextField fNama = Theme.inputField(18);
        fNama.setText(s.getNamaSupplier());
        JTextField fAlamat = Theme.inputField(18);
        fAlamat.setText(s.getAlamat());
        JTextField fTelp = Theme.inputField(18);
        fTelp.setText(s.getNoTelp());

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Nama Supplier:"));
        form.add(fNama);
        form.add(new JLabel("Alamat:"));
        form.add(fAlamat);
        form.add(new JLabel("No. Telepon:"));
        form.add(fTelp);

        int res = JOptionPane.showConfirmDialog(this, form, "Edit Supplier", JOptionPane.OK_CANCEL_OPTION);
        if (res == JOptionPane.OK_OPTION) {
            s.setNamaSupplier(fNama.getText().trim());
            s.setAlamat(fAlamat.getText().trim());
            s.setNoTelp(fTelp.getText().trim());
            if (supplierDAO.update(s)) {
                loadData();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Supplier berhasil diperbarui.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui supplier.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    public void hapusSupplier() {
        int row = tblSupplier.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih supplier yang akan dihapus.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus supplier terpilih?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            if (supplierDAO.delete(id)) {
                loadData();
                if (onDataChanged != null) onDataChanged.run();
                JOptionPane.showMessageDialog(this, "Supplier berhasil dihapus.");
            } else {
                JOptionPane.showMessageDialog(this, "Gagal menghapus supplier.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
