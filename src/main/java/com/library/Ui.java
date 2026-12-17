package com.library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;

public final class Ui {
    private Ui() {}

    public static final Color NAVY = new Color(28, 43, 67);
    public static final Color TEAL = new Color(0, 130, 130);
    public static final Color BACKGROUND = new Color(245, 247, 250);

    public static JButton button(String label) {
        JButton b = new JButton(label);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    public static JPanel page(String title) {
        JPanel panel = new JPanel(new BorderLayout(12, 12));
        panel.setBorder(BorderFactory.createEmptyBorder(18, 18, 18, 18));
        panel.setBackground(BACKGROUND);
        JLabel heading = new JLabel(title);
        heading.setFont(heading.getFont().deriveFont(Font.BOLD, 22f));
        panel.add(heading, BorderLayout.NORTH);
        return panel;
    }

    public static DefaultTableModel model(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    public static void error(Component parent, Exception ex) {
        ex.printStackTrace();
        String message = ex instanceof SQLException
            ? "Database error. Check that MySQL is running, the schema exists, and your DB settings are correct.\n" + ex.getMessage()
            : ex.getMessage();
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static String ask(Component parent, String prompt) {
        return JOptionPane.showInputDialog(parent, prompt);
    }

    public static Integer askInt(Component parent, String prompt) {
        String s = ask(parent, prompt);
        if (s == null) return null;
        try {
            int value = Integer.parseInt(s.trim());
            if (value < 0) throw new NumberFormatException();
            return value;
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(parent, "Enter a valid non-negative whole number.");
            return null;
        }
    }
}
