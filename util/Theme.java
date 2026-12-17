package util;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.JTableHeader;

public final class Theme {
    public static final Color SLATE = new Color(30, 41, 59);
    public static final Color SLATE_LIGHT = new Color(51, 65, 85);
    public static final Color TEAL = new Color(15, 118, 110);
    public static final Color TEAL_BG = new Color(224, 246, 243);
    public static final Color HIJAU = new Color(21, 128, 61);
    public static final Color HIJAU_BG = new Color(220, 252, 231);
    public static final Color AMBER = new Color(180, 83, 9);
    public static final Color AMBER_BG = new Color(254, 243, 199);
    public static final Color MERAH = new Color(185, 28, 28);
    public static final Color MERAH_BG = new Color(254, 226, 226);
    public static final Color BIRU = new Color(29, 78, 216);
    public static final Color BIRU_BG = new Color(219, 234, 254);
    public static final Color TEKS = new Color(30, 41, 59);
    public static final Color REDUP = new Color(100, 116, 139);
    public static final Color LATAR = new Color(248, 250, 252);
    public static final Color GARIS = new Color(203, 213, 225);
    public static final Color PUTIH = Color.WHITE;

    private Theme() {}

    public static JLabel label(String teks, int ukuran, boolean tebal, Color warna) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font(Font.SANS_SERIF, tebal ? Font.BOLD : Font.PLAIN, ukuran));
        l.setForeground(warna);
        return l;
    }

    public static JLabel badge(String teks, Color fg, Color bg) {
        JLabel l = new JLabel(teks);
        l.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 11));
        l.setForeground(fg);
        l.setBackground(bg);
        l.setOpaque(true);
        l.setBorder(new EmptyBorder(4, 10, 4, 10));
        return l;
    }

    public static JButton tombol(String teks, boolean utama) {
        JButton b = new JButton(teks);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        b.setBackground(utama ? TEAL : PUTIH);
        b.setForeground(utama ? PUTIH : SLATE);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(utama ? TEAL.darker() : GARIS),
                new EmptyBorder(8, 14, 8, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton tombolWarna(String teks, Color bg, Color fg) {
        JButton b = new JButton(teks);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        b.setBackground(bg);
        b.setForeground(fg);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(bg.darker()),
                new EmptyBorder(8, 14, 8, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JButton tombolBahaya(String teks) {
        JButton b = new JButton(teks);
        b.setUI(new javax.swing.plaf.basic.BasicButtonUI());
        b.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        b.setBackground(MERAH_BG);
        b.setForeground(MERAH);
        b.setFocusPainted(false);
        b.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(MERAH),
                new EmptyBorder(8, 14, 8, 14)));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JPanel panel(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setOpaque(false);
        return p;
    }

    public static JPanel kartu(LayoutManager layout) {
        JPanel p = new JPanel(layout);
        p.setBackground(PUTIH);
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                new EmptyBorder(16, 18, 16, 18)));
        return p;
    }

    public static void halaman(JPanel panel) {
        panel.setBackground(LATAR);
        panel.setBorder(new EmptyBorder(18, 20, 18, 20));
    }

    public static JTextField inputField(int kolom) {
        JTextField tf = new JTextField(kolom);
        tf.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        tf.setForeground(TEKS);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                new EmptyBorder(7, 10, 7, 10)));
        return tf;
    }

    public static JPasswordField passwordField(int kolom) {
        JPasswordField pf = new JPasswordField(kolom);
        pf.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 14));
        pf.setForeground(TEKS);
        pf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS),
                new EmptyBorder(7, 10, 7, 10)));
        return pf;
    }

    public static void styleTable(JTable tabel) {
        tabel.setRowHeight(30);
        tabel.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 13));
        tabel.setForeground(TEKS);
        tabel.setGridColor(GARIS);
        tabel.setSelectionBackground(TEAL_BG);
        tabel.setSelectionForeground(SLATE);
        tabel.setFillsViewportHeight(true);
        tabel.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JTableHeader header = tabel.getTableHeader();
        header.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 13));
        header.setBackground(SLATE);
        header.setForeground(PUTIH);
        header.setReorderingAllowed(false);
        header.setPreferredSize(new Dimension(0, 34));
    }
}
