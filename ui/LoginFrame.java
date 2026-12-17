package ui;

import dao.UserDAO;
import java.awt.*;
import javax.swing.*;
import model.User;
import util.Theme;

public class LoginFrame extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;

    public LoginFrame() {
        initComponents();
    }

    public void initComponents() {
        setTitle("Login - Smart Warehouse");
        setSize(420, 340);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = Theme.panel(new BorderLayout());
        Theme.halaman(root);

        JPanel card = Theme.kartu(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 4, 6, 4);
        gbc.gridx = 0;

        gbc.gridy = 0;
        JLabel title = Theme.label("Smart Warehouse", 20, true, Theme.SLATE);
        title.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(title, gbc);

        gbc.gridy = 1;
        JLabel sub = Theme.label("Masuk ke sistem manajemen gudang", 12, false, Theme.REDUP);
        sub.setHorizontalAlignment(SwingConstants.CENTER);
        card.add(sub, gbc);

        gbc.gridy = 2;
        card.add(Theme.label("Username", 13, true, Theme.TEKS), gbc);

        gbc.gridy = 3;
        txtUsername = Theme.inputField(20);
        card.add(txtUsername, gbc);

        gbc.gridy = 4;
        card.add(Theme.label("Password", 13, true, Theme.TEKS), gbc);

        gbc.gridy = 5;
        txtPassword = Theme.passwordField(20);
        card.add(txtPassword, gbc);

        gbc.gridy = 6;
        gbc.insets = new Insets(14, 4, 4, 4);
        btnLogin = Theme.tombol("Masuk", true);
        btnLogin.addActionListener(e -> btnLoginActionPerformed());
        card.add(btnLogin, gbc);

        root.add(card, BorderLayout.CENTER);
        add(root);
        getRootPane().setDefaultButton(btnLogin);
    }

    public void btnLoginActionPerformed() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan password wajib diisi.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        UserDAO userDAO = new UserDAO();
        User user = userDAO.login(username, password);
        if (user != null) {
            dispose();
            new DashboardFrame(user).setVisible(true);
        } else {
            JOptionPane.showMessageDialog(this, "Username atau password salah!", "Login Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }
}
