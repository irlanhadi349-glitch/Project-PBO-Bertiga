package ui;

import dao.BarangDAO;
import dao.SupplierDAO;
import java.awt.*;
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
                        bDao.getStokMenipis().size()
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
        barangPanel = new BarangPanel(bisaKelolaBarang);
        transaksiPanel = new TransaksiPanel(user, () -> barangPanel.loadData());

        tabbedPane.addTab("Data Barang", barangPanel);
        if (user.memilikiAkses("KELOLA_SUPPLIER")) {
            supplierPanel = new SupplierPanel();
            tabbedPane.addTab("Data Supplier", supplierPanel);
        }
        tabbedPane.addTab("Transaksi Stok", transaksiPanel);
    }

    @Override
    public void onStokMenipis(List<Barang> daftar) {
        SwingUtilities.invokeLater(() -> {
            if (daftar == null || daftar.isEmpty()) {
                lblNotifikasi.setText("Stok Aman");
                lblNotifikasi.setForeground(Theme.HIJAU);
                lblNotifikasi.setBackground(Theme.HIJAU_BG);
            } else {
                StringBuilder sb = new StringBuilder("Stok Menipis (" + daftar.size() + "): ");
                for (int i = 0; i < daftar.size(); i++) {
                    sb.append(daftar.get(i).getNamaBarang());
                    if (i < daftar.size() - 1) sb.append(", ");
                }
                lblNotifikasi.setText(sb.toString());
                lblNotifikasi.setForeground(Theme.MERAH);
                lblNotifikasi.setBackground(Theme.MERAH_BG);
            }
        });
    }

    public void logout() {
        if (monitorThread != null) {
            monitorThread.berhenti();
        }
        dispose();
        new LoginFrame().setVisible(true);
    }
}
