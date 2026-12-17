package com.library;

import java.io.Console;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.Scanner;

public final class SetupAdmin {
    private SetupAdmin() {}

    public static void main(String[] args) throws Exception {
        Console console = System.console();
        Scanner scanner = new Scanner(System.in);
        System.out.print("Choose admin username: ");
        String username = scanner.nextLine().trim();
        char[] password;
        if (console != null) {
            password = console.readPassword("Choose admin password (min 8 characters): ");
        } else {
            System.out.print("Choose admin password (input will be visible in this terminal): ");
            password = scanner.nextLine().toCharArray();
        }
        if (username.isBlank() || password.length < 8) {
            Arrays.fill(password, '\0');
            System.err.println("Username is required and password must be at least 8 characters.");
            System.exit(1);
        }
        String sql = "INSERT INTO admins(username, password_hash) VALUES (?, ?)";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, PasswordUtil.hash(password));
            ps.executeUpdate();
            System.out.println("Admin account created. You can now launch the application.");
        } catch (SQLException ex) {
            if (ex.getErrorCode() == 1062) {
                System.err.println("That username already exists. Choose another username.");
            } else {
                throw ex;
            }
        } finally {
            Arrays.fill(password, '\0');
        }
    }
}
