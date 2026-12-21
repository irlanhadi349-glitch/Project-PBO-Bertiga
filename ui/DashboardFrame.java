package ui;

import dao.BarangDAO;
import dao.SupplierDAO;
import java.awt.*;
import java.util.Collections;
import java.util.List;
import javax.swing.*;
import model.AdminGudang;
import model.Barang;
import model.User;
import thread.StokListener;
import thread.StokMonitorThread;
import util.Theme;

public class DashboardFrame extends JFrame implements StokListener {
    private User user;
    private JTabbedPane tabbedPane;
    private JLabel lblNotifikasi;
    private StokMonitorThread monitorThread;
    private BarangPanel barangPanel;
    private SupplierPanel supplierPanel;
    private TransaksiPanel transaksiPanel;
    private List<Barang> daftarStokKosong = Collections.emptyList();
    private List<Barang> daftarStokMenipis = Collections.emptyList();

    public DashboardFrame(User user) {
        this.user = user;
        initComponents();
        aturMenuBerdasarkanRole();

        BarangDAO barangDAO = new BarangDAO();
        monitorThread = new StokMonitorThread(barangDAO, this, 4000);
        monitorThread.start();
    }

    private void initComponents() {
        setTitle("Smart Warehouse - " + user.getNama() + " [" + user.getRole() + "]");
        setSize(1020, 660);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        JPanel topBar = new JPanel(new BorderLayout(12, 12));
        topBar.setBackground(Theme.SLATE);
        topBar.setBorder(BorderFactory.createEmptyBorder(12, 18, 12, 18));

        JPanel leftInfo = Theme.panel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        leftInfo.add(Theme.label("Smart Warehouse", 16, true, Theme.PUTIH));
        leftInfo.add(Theme.badge(user.getNama() + " (" + user.getRole() + ")", Theme.BIRU, Theme.BIRU_BG));
        lblNotifikasi = Theme.badge("Memeriksa stok...", Theme.TEAL, Theme.TEAL_BG);
        leftInfo.add(lblNotifikasi);

        JPanel rightActions = Theme.panel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        if (user instanceof AdminGudang) {
            JButton btnStat = Theme.tombol("Statistik Gudang", false);
            btnStat.addActionListener(e -> {
                BarangDAO bDao = new BarangDAO();
                SupplierDAO sDao = new SupplierDAO();
                String info = ((AdminGudang) user).lihatStatistik(
                        bDao.getAll().size(),
                        sDao.getAll().size(),
                        bDao.getStokMenipis().size(),
                        bDao.getStokKosong().size()
                );
                JOptionPane.showMessageDialog(this, info, "Statistik Gudang", JOptionPane.INFORMATION_MESSAGE);
            });
            rightActions.add(btnStat);
        }

        JButton btnLogout = Theme.tombolBahaya("Logout");
        btnLogout.addActionListener(e -> logout());
        rightActions.add(btnLogout);

        topBar.add(leftInfo, BorderLayout.WEST);
        topBar.add(rightActions, BorderLayout.EAST);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));

        add(topBar, BorderLayout.NORTH);
        add(tabbedPane, BorderLayout.CENTER);
    }

    public void aturMenuBerdasarkanRole() {
        tabbedPane.removeAll();
        boolean bisaKelolaBarang = user.memilikiAkses("KELOLA_BARANG");
        barangPanel = new BarangPanel(bisaKelolaBarang, () -> {
            if (transaksiPanel != null) {
                transaksiPanel.muatCombo();
            }
        });
        transaksiPanel = new TransaksiPanel(user, () -> barangPanel.loadData());

        tabbedPane.addTab("Data Barang", barangPanel);
        if (user.memilikiAkses("KELOLA_SUPPLIER")) {
            supplierPanel = new SupplierPanel(() -> {
                barangPanel.loadData();
                transaksiPanel.muatCombo();
            });
            tabbedPane.addTab("Data Supplier", supplierPanel);
        }
        tabbedPane.addTab("Transaksi Stok", transaksiPanel);
    }

    @Override
    public void onStokKosong(List<Barang> daftar) {
        SwingUtilities.invokeLater(() -> {
            this.daftarStokKosong = (daftar == null) ? Collections.emptyList() : daftar;
            perbaruiNotifikasiStok();
        });
    }

    @Override
    public void onStokMenipis(List<Barang> daftar) {
        SwingUtilities.invokeLater(() -> {
            this.daftarStokMenipis = (daftar == null) ? Collections.emptyList() : daftar;
            perbaruiNotifikasiStok();
        });
    }

    private void perbaruiNotifikasiStok() {
        boolean adaKosong = !daftarStokKosong.isEmpty();
        boolean adaMenipis = !daftarStokMenipis.isEmpty();

        if (!adaKosong && !adaMenipis) {
            lblNotifikasi.setText("Stok Aman");
            lblNotifikasi.setForeground(Theme.HIJAU);
            lblNotifikasi.setBackground(Theme.HIJAU_BG);
            return;
        }

        StringBuilder sb = new StringBuilder();
        if (adaKosong) {
            sb.append("Stok Kosong (").append(daftarStokKosong.size()).append("): ");
            for (int i = 0; i < daftarStokKosong.size(); i++) {
                sb.append(daftarStokKosong.get(i).getNamaBarang());
                if (i < daftarStokKosong.size() - 1) sb.append(", ");
            }
        }
        if (adaMenipis) {
            if (adaKosong) sb.append(" | ");
            sb.append("Stok Menipis (").append(daftarStokMenipis.size()).append("): ");
            for (int i = 0; i < daftarStokMenipis.size(); i++) {
                sb.append(daftarStokMenipis.get(i).getNamaBarang());
                if (i < daftarStokMenipis.size() - 1) sb.append(", ");
            }
        }

        lblNotifikasi.setText(sb.toString());
        if (adaKosong) {
            lblNotifikasi.setForeground(Theme.MERAH);
            lblNotifikasi.setBackground(Theme.MERAH_BG);
        } else {
            lblNotifikasi.setForeground(Theme.AMBER);
            lblNotifikasi.setBackground(Theme.AMBER_BG);
        }
    }

    public void logout() {
        if (monitorThread != null) {
            monitorThread.berhenti();
        }
        dispose();
        new LoginFrame().setVisible(true);
    }
}
