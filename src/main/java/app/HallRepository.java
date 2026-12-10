package app;

import java.sql.*;
import java.util.ArrayList;

public class HallRepository {
    private final Connection conn;
    
    public HallRepository(Connect db){
        conn = db.getConnection();
    }
    public ArrayList<Hall> loadAll() throws SQLException{
        String sql = """
                     SELECT id, name, type, rows_count, seats_per_row
                     FROM halls
                     ORDER BY name
                     """;
        ArrayList<Hall> list = new ArrayList<>();
        try(PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()){
            while(rs.next()){
                list.add(new Hall(rs.getInt("id"), rs.getString("name"), rs.getString("type"),
                        rs.getInt("rows_count"), rs.getInt("seats_per_row")));
            }
        }
        return list;
    }
    public void insert(Hall h) throws SQLException {
        String sql = """
                     INSERT INTO halls (name, type, rows_count, seats_per_row)
                     VALUES (?, ?, ?, ?)
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, h.getName());
            stmt.setString(2, h.getType());
            stmt.setInt(3, h.getRowsCount());
            stmt.setInt(4, h.getSeatsPerRow());
            stmt.executeUpdate();
        }
    }
    public void update(Hall h) throws SQLException {
        String sql = """
                     UPDATE halls
                     SET name = ?, type = ?, rows_count = ?, seats_per_row = ?
                     WHERE id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, h.getName());
            stmt.setString(2, h.getType());
            stmt.setInt(3, h.getRowsCount());
            stmt.setInt(4, h.getSeatsPerRow());
            stmt.setInt(5, h.getId());
            stmt.executeUpdate();
        }
    }
    public boolean hasScreenings(int hallId) throws SQLException {
        String sql = """
                     SELECT COUNT(*)
                     FROM screenings
                     WHERE hall_id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, hallId);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
    public void delete(int id) throws SQLException {
        String sql = """
                     DELETE FROM halls
                     WHERE id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }
    public Hall findById(int id) throws SQLException {
        String sql = """
                     SELECT id, name, type, rows_count, seats_per_row
                     FROM halls
                     WHERE id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Hall(rs.getInt("id"), rs.getString("name"), rs.getString("type"),
                            rs.getInt("rows_count"), rs.getInt("seats_per_row"));
                }
            }
        }
        return null;
    }
}
