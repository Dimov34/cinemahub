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
                     WHERE (username = ? OR email = ?) AND password = ?
                     """;
        User user = null;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, username);
            stmt.setString(3, new String(password));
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

    public boolean usernameExists(String username) throws SQLException {
        String sql = """
                 SELECT id FROM users WHERE username = ?
                 """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean emailExists(String email) throws SQLException {
        String sql = """
                 SELECT id FROM users WHERE email = ?
                 """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, email);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(User user, char[] password) throws SQLException {
        String sql = """
                 INSERT INTO users (full_name, email, username, password, status, points)
                 VALUES (?, ?, ?, ?, ?, ?)
                 """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getUsername());
            stmt.setString(4, new String(password));
            stmt.setString(5, user.getStatus());
            stmt.setInt(6, user.getPoints());
            stmt.executeUpdate();
        }
    }

    public void addPoints(int userId, int points) throws SQLException {
        String sql = """
                 UPDATE users SET points = points + ? WHERE id = ?
                 """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, points);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }
}
