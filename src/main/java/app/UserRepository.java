package app;

import java.sql.*;

public class UserRepository {

    private final Connection conn;

    public UserRepository(Connect db) {
        conn = db.getConnection();
    }

    public User login(String username, char[] password) throws SQLException {
        String sql = """
                     SELECT id, full_name, email, username, status, points
                     FROM users
                     WHERE username = ? AND password = ?
                     """;
        User user = null;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, new String(password));
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    user = new User(rs.getInt("id"),
                            rs.getString("full_name"),
                            rs.getString("email"),
                            rs.getString("username"),
                            rs.getString("status"),
                            rs.getInt("points"));
                }
            }
        }
        return user;
    }
}