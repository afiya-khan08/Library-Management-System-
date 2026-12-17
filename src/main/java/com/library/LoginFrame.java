
package com.library;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.Arrays;

public final class LoginFrame extends JFrame {
    private final JTextField username = new JTextField(20);
    private final JPasswordField password = new JPasswordField(20);

    public LoginFrame() {
        setTitle("Library Management System | Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 360);
        setLocationRelativeTo(null);
        setResizable(false);

        JPanel root = new JPanel(new GridBagLayout());
        root.setBackground(Ui.BACKGROUND);

        JPanel card = new JPanel(new GridBagLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createEmptyBorder(25, 28, 25, 28));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(7, 5, 7, 5);
        c.fill = GridBagConstraints.HORIZONTAL;
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;

        JLabel title = new JLabel(
            "Library Management", SwingConstants.CENTER);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 23f));
        title.setForeground(Ui.NAVY);
        card.add(title, c);

        c.gridwidth = 1;
        c.gridy++;
        c.gridx = 0;
        card.add(new JLabel("Username"), c);
        c.gridx = 1;
        card.add(username, c);

        c.gridy++;
        c.gridx = 0;
        card.add(new JLabel("Password"), c);
        c.gridx = 1;
        card.add(password, c);

        c.gridy++;
        c.gridx = 0;
        c.gridwidth = 2;

        JButton login = Ui.button("Sign in");
        login.setBackground(Ui.TEAL);
        login.setForeground(Color.WHITE);
        card.add(login, c);

        c.gridy++;
        JButton reset = Ui.button("Create / Reset Admin Account");
        card.add(reset, c);

        c.gridy++;
        JLabel hint = new JLabel(
            "Create or reset your admin credentials",
            SwingConstants.CENTER);
        hint.setForeground(Color.GRAY);
        card.add(hint, c);

        root.add(card);
        setContentPane(root);

        login.addActionListener(e -> doLogin());
        reset.addActionListener(e -> createOrResetAdmin());
        getRootPane().setDefaultButton(login);
    }

    private void doLogin() {
        char[] secret = password.getPassword();

        try {
            if (AuthService.authenticate(
                    username.getText().trim(), secret)) {
                String name = username.getText().trim();
                dispose();
                new MainFrame(name).setVisible(true);
            } else {
                JOptionPane.showMessageDialog(
                    this,
                    "Invalid username or password. Try creating or resetting your admin account.",
                    "Sign-in failed",
                    JOptionPane.WARNING_MESSAGE
                );
            }
        } catch (Exception ex) {
            Ui.error(this, ex);
        } finally {
            Arrays.fill(secret, '\0');
            password.setText("");
        }
    }

    private void createOrResetAdmin() {
        JTextField nameField =
            new JTextField(username.getText().trim(), 20);
        JPasswordField newPassword = new JPasswordField(20);
        JPasswordField confirmPassword = new JPasswordField(20);

        JPanel form = new JPanel(new GridLayout(3, 2, 8, 8));
        form.add(new JLabel("Admin username"));
        form.add(nameField);
        form.add(new JLabel("New password (8+ characters)"));
        form.add(newPassword);
        form.add(new JLabel("Confirm password"));
        form.add(confirmPassword);

        int choice = JOptionPane.showConfirmDialog(
            this, form, "Create / Reset Admin Account",
            JOptionPane.OK_CANCEL_OPTION,
            JOptionPane.PLAIN_MESSAGE
        );

        if (choice != JOptionPane.OK_OPTION) return;

        String name = nameField.getText().trim();
        char[] first = newPassword.getPassword();
        char[] second = confirmPassword.getPassword();

        try {
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this, "Enter a username.");
                return;
            }

            if (first.length < 8) {
                JOptionPane.showMessageDialog(
                    this, "Password must be at least 8 characters.");
                return;
            }

            if (!Arrays.equals(first, second)) {
                JOptionPane.showMessageDialog(
                    this, "The passwords do not match.");
                return;
            }

            String hash = PasswordUtil.hash(first);

            String sql =
                "INSERT INTO admins (username, password_hash) " +
                "VALUES (?, ?) " +
                "ON DUPLICATE KEY UPDATE password_hash = ?";

            try (Connection con = Db.getConnection();
                 PreparedStatement ps = con.prepareStatement(sql)) {

                ps.setString(1, name);
                ps.setString(2, hash);
                ps.setString(3, hash);
                ps.executeUpdate();
            }

            username.setText(name);
            password.setText("");

            JOptionPane.showMessageDialog(
                this,
                "Admin account saved successfully!\n" +
                "You can now sign in with your new credentials.",
                "Success",
                JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception ex) {
            Ui.error(this, ex);
        } finally {
            Arrays.fill(first, '\0');
            Arrays.fill(second, '\0');
            newPassword.setText("");
            confirmPassword.setText("");
        }
    }
}
