package com.library;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public final class BooksPanel extends JPanel {
    private final DefaultTableModel model = Ui.model("ID", "ISBN", "Title", "Author", "Category", "Total", "Available");
    private final JTable table = new JTable(model);
    private final JTextField search = new JTextField(22);

    public BooksPanel() {
        super(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        setBackground(Ui.BACKGROUND);
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        top.setOpaque(false);
        top.add(new JLabel("Search title/author:"));
        top.add(search);
        JButton find = Ui.button("Search"), all = Ui.button("Show all");
        top.add(find); top.add(all);
        add(top, BorderLayout.NORTH);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setAutoCreateRowSorter(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEFT));
        actions.setOpaque(false);
        JButton add = Ui.button("Add book"), edit = Ui.button("Edit selected"),
            delete = Ui.button("Delete selected"), refresh = Ui.button("Refresh");
        actions.add(add); actions.add(edit); actions.add(delete); actions.add(refresh);
        add(actions, BorderLayout.SOUTH);

        find.addActionListener(e -> load(search.getText().trim()));
        all.addActionListener(e -> { search.setText(""); load(""); });
        refresh.addActionListener(e -> load(""));
        add.addActionListener(e -> addBook());
        edit.addActionListener(e -> editBook());
        delete.addActionListener(e -> deleteBook());
        load("");
    }

    private void load(String term) {
        model.setRowCount(0);
        String sql = "SELECT id,isbn,title,author,category,total_copies,available_copies FROM books " +
            "WHERE title LIKE ? OR author LIKE ? OR isbn LIKE ? ORDER BY title";
        try (Connection con = Db.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {
            String pattern = "%" + term + "%";
            ps.setString(1, pattern); ps.setString(2, pattern); ps.setString(3, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) model.addRow(new Object[]{
                    rs.getLong("id"), rs.getString("isbn"), rs.getString("title"),
                    rs.getString("author"), rs.getString("category"),
                    rs.getInt("total_copies"), rs.getInt("available_copies")
                });
            }
        } catch (Exception ex) { Ui.error(this, ex); }
    }

    private void addBook() {
        JTextField isbn = new JTextField(), title = new JTextField(), author = new JTextField(),
            category = new JTextField("General"), copies = new JTextField("1");
        JPanel form = form(new String[]{"ISBN (optional)", "Title", "Author", "Category", "Total copies"},
            new JComponent[]{isbn, title, author, category, copies});
        if (JOptionPane.showConfirmDialog(this, form, "Add book", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try {
            String t = title.getText().trim(), a = author.getText().trim(), cat = category.getText().trim();
            int n = Integer.parseInt(copies.getText().trim());
            if (t.isEmpty() || a.isEmpty() || n < 1) throw new IllegalArgumentException("Title/author are required and copies must be at least 1.");
            String code = isbn.getText().trim();
            try (Connection con = Db.getConnection(); PreparedStatement ps = con.prepareStatement(
                "INSERT INTO books(isbn,title,author,category,total_copies,available_copies) VALUES(?,?,?,?,?,?)")) {
                ps.setString(1, code.isEmpty() ? null : code); ps.setString(2, t); ps.setString(3, a);
                ps.setString(4, cat.isEmpty() ? "General" : cat); ps.setInt(5, n); ps.setInt(6, n);
                ps.executeUpdate();
            }
            load(search.getText().trim());
        } catch (Exception ex) { Ui.error(this, ex); }
    }

    private void editBook() {
        int row = selectedRow(); if (row < 0) return;
        long id = ((Number) model.getValueAt(row, 0)).longValue();
        JTextField isbn = new JTextField(str(model.getValueAt(row,1)));
        JTextField title = new JTextField(str(model.getValueAt(row,2)));
        JTextField author = new JTextField(str(model.getValueAt(row,3)));
        JTextField category = new JTextField(str(model.getValueAt(row,4)));
        JTextField total = new JTextField(str(model.getValueAt(row,5)));
        JPanel form = form(new String[]{"ISBN (optional)", "Title", "Author", "Category", "Total copies"},
            new JComponent[]{isbn,title,author,category,total});
        if (JOptionPane.showConfirmDialog(this, form, "Edit book", JOptionPane.OK_CANCEL_OPTION) != JOptionPane.OK_OPTION) return;
        try (Connection con = Db.getConnection()) {
            con.setAutoCommit(false);
            try {
                int newTotal = Integer.parseInt(total.getText().trim());
                try (PreparedStatement check = con.prepareStatement("SELECT total_copies,available_copies FROM books WHERE id=? FOR UPDATE")) {
                    check.setLong(1,id);
                    try (ResultSet rs = check.executeQuery()) {
                        if (!rs.next()) throw new IllegalArgumentException("Book not found.");
                        int oldTotal = rs.getInt(1), oldAvailable = rs.getInt(2);
                        int issued = oldTotal - oldAvailable;
                        if (newTotal < issued || newTotal < 1) throw new IllegalArgumentException("Total copies cannot be less than copies currently on loan.");
                        try (PreparedStatement ps = con.prepareStatement("UPDATE books SET isbn=?,title=?,author=?,category=?,total_copies=?,available_copies=? WHERE id=?")) {
                            String code = isbn.getText().trim();
                            ps.setString(1, code.isEmpty()?null:code); ps.setString(2,title.getText().trim());
                            ps.setString(3,author.getText().trim()); ps.setString(4,category.getText().trim());
                            ps.setInt(5,newTotal); ps.setInt(6,newTotal-issued); ps.setLong(7,id);
                            ps.executeUpdate();
                        }
                    }
                }
                con.commit();
            } catch (Exception ex) { con.rollback(); throw ex; }
        } catch (Exception ex) { Ui.error(this, ex); }
        load(search.getText().trim());
    }

    private void deleteBook() {
        int row = selectedRow(); if (row < 0) return;
        long id = ((Number) model.getValueAt(row,0)).longValue();
        if (JOptionPane.showConfirmDialog(this, "Delete this book? Books with loan history cannot be deleted.", "Confirm", JOptionPane.YES_NO_OPTION) != JOptionPane.YES_OPTION) return;
        try (Connection con = Db.getConnection(); PreparedStatement ps = con.prepareStatement("DELETE FROM books WHERE id=?")) {
            ps.setLong(1,id); ps.executeUpdate(); load(search.getText().trim());
        } catch (Exception ex) { Ui.error(this, ex); }
    }

    private int selectedRow() {
        int view = table.getSelectedRow();
        if (view < 0) { JOptionPane.showMessageDialog(this, "Select a row first."); return -1; }
        return table.convertRowIndexToModel(view);
    }

    private static JPanel form(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridLayout(labels.length,2,8,8));
        for (int i=0;i<labels.length;i++) { p.add(new JLabel(labels[i])); p.add(fields[i]); }
        return p;
    }
    private static String str(Object v) { return v == null ? "" : v.toString(); }
}
