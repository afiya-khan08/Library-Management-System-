package com.library;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public final class AuthService {
    private AuthService() {}

    public static boolean authenticate(String username, char[] password) throws SQLException {
        String sql = "SELECT password_hash FROM admins WHERE username = ?";
        try (Connection con = Db.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setString(1, username.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() && PasswordUtil.verify(password, rs.getString("password_hash"));
            }
        }
    }
}
