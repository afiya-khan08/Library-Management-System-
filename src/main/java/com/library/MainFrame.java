package com.library;

import javax.swing.*;
import java.awt.*;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public final class MainFrame extends JFrame {
    private final JLabel books = new JLabel("0", SwingConstants.CENTER);
    private final JLabel available = new JLabel("0", SwingConstants.CENTER);
    private final JLabel members = new JLabel("0", SwingConstants.CENTER);
    private final JLabel loans = new JLabel("0", SwingConstants.CENTER);
    private final JLabel status = new JLabel(" Signed in as admin ");

    public MainFrame(String username) {
        setTitle("Library Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1000, 650));
        setSize(1120, 720);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Ui.BACKGROUND);
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Ui.NAVY);
        header.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel title = new JLabel("LIBRARY MANAGEMENT SYSTEM");
        title.setForeground(Color.WHITE);
        title.setFont(title.getFont().deriveFont(Font.BOLD, 20f));
        JLabel user = new JLabel("Admin: " + username + "   ");
        user.setForeground(Color.WHITE);
        JButton logout = Ui.button("Log out");
        logout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        right.setOpaque(false);
        right.add(user); right.add(logout);
        header.add(title, BorderLayout.WEST);
        header.add(right, BorderLayout.EAST);

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Dashboard", dashboard());
        tabs.addTab("Books", new BooksPanel());
        tabs.addTab("Members", new MembersPanel());
        tabs.addTab("Issue / Return", new LoansPanel());
        tabs.addChangeListener(e -> refreshDashboard());

        status.setBorder(BorderFactory.createEmptyBorder(7, 10, 7, 10));
        root.add(header, BorderLayout.NORTH);
        root.add(tabs, BorderLayout.CENTER);
        root.add(status, BorderLayout.SOUTH);
        setContentPane(root);
        refreshDashboard();
    }

    private JPanel dashboard() {
        JPanel p = Ui.page("Dashboard");
        JPanel body = new JPanel(new BorderLayout(12, 20));
        body.setOpaque(false);
        JLabel welcome = new JLabel("<html><h2>Welcome to your library</h2><p>Manage books, members and borrowing activity from one place.</p></html>");
        body.add(welcome, BorderLayout.NORTH);
        JPanel cards = new JPanel(new GridLayout(1, 4, 14, 14));
        cards.setOpaque(false);
        cards.add(statCard("Book titles", books));
        cards.add(statCard("Available copies", available));
        cards.add(statCard("Members", members));
        cards.add(statCard("Active loans", loans));
        body.add(cards, BorderLayout.CENTER);
        JButton refresh = Ui.button("Refresh statistics");
        refresh.addActionListener(e -> refreshDashboard());
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottom.setOpaque(false); bottom.add(refresh);
        body.add(bottom, BorderLayout.SOUTH);
        p.add(body, BorderLayout.CENTER);
        return p;
    }

    private JPanel statCard(String title, JLabel value) {
        JPanel card = new JPanel(new BorderLayout(5, 12));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(225, 230, 236)),
            BorderFactory.createEmptyBorder(20, 12, 20, 12)));
        JLabel label = new JLabel(title, SwingConstants.CENTER);
        label.setForeground(Color.DARK_GRAY);
        value.setFont(value.getFont().deriveFont(Font.BOLD, 30f));
        value.setForeground(Ui.TEAL);
        card.add(label, BorderLayout.NORTH);
        card.add(value, BorderLayout.CENTER);
        return card;
    }

    private void refreshDashboard() {
        try (Connection con = Db.getConnection()) {
            books.setText(queryCount(con, "SELECT COUNT(*) FROM books"));
            available.setText(queryCount(con, "SELECT COALESCE(SUM(available_copies),0) FROM books"));
            members.setText(queryCount(con, "SELECT COUNT(*) FROM members"));
            loans.setText(queryCount(con, "SELECT COUNT(*) FROM loans WHERE return_date IS NULL"));
            status.setText(" Connected to library database ");
        } catch (Exception ex) {
            status.setText(" Database not connected ");
        }
    }

    private String queryCount(Connection con, String sql) throws Exception {
        try (PreparedStatement ps = con.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            rs.next();
            return rs.getString(1);
        }
    }
}
