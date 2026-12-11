package app;

import java.sql.*;
import java.util.ArrayList;

public class TicketRepository {
    private final Connection conn;

    public TicketRepository(Connect db) {
        conn = db.getConnection();
    }
    public ArrayList<String> loadTakenSeats(int screeningId) throws SQLException {
        String sql = """
                     SELECT seat_row, seat_no
                     FROM tickets
                     WHERE screening_id = ?
                     ORDER BY seat_row, seat_no
                     """;
        ArrayList<String> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, screeningId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(rs.getString("seat_row") + rs.getInt("seat_no"));
                }
            }
        }
        return list;
    }
    public void insert(Ticket t) throws SQLException {
        String sql = """
                     INSERT INTO tickets (user_id, screening_id, seat_row, seat_no, price, bought_at)
                     VALUES (?, ?, ?, ?, ?, strftime('%Y-%m-%d %H:%M', 'now', 'localtime'))
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, t.getUserId());
            stmt.setInt(2, t.getScreeningId());
            stmt.setString(3, t.getSeatRow());
            stmt.setInt(4, t.getSeatNo());
            stmt.setDouble(5, t.getPrice());
            stmt.executeUpdate();
        }
    }
    public ArrayList<Ticket> loadByUser(int userId) throws SQLException {
        String sql = """
                     SELECT t.id, t.user_id, t.screening_id, t.seat_row, t.seat_no, t.price, t.bought_at,
                            m.title, s.date, s.time, h.name AS hall_name
                     FROM tickets t
                     JOIN screenings s ON t.screening_id = s.id
                     JOIN movies m ON s.movie_id = m.id
                     JOIN halls h ON s.hall_id = h.id
                     WHERE t.user_id = ?
                     ORDER BY s.date DESC, s.time DESC
                     """;
        ArrayList<Ticket> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(new Ticket(rs.getInt("id"), rs.getInt("user_id"), rs.getInt("screening_id"),
                            rs.getString("seat_row"), rs.getInt("seat_no"), rs.getDouble("price"),
                            rs.getString("bought_at"), rs.getString("title"), rs.getString("date"),
                            rs.getString("time"), rs.getString("hall_name")));
                }
            }
        }
        return list;
    }
    public boolean isUpcoming(int ticketId) throws SQLException {
        String sql = """
                     SELECT COUNT(*)
                     FROM tickets t
                     JOIN screenings s ON t.screening_id = s.id
                     WHERE t.id = ?
                       AND s.date || ' ' || s.time > strftime('%Y-%m-%d %H:%M', 'now', 'localtime')
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }
    public void delete(int ticketId, int userId) throws SQLException {
        String sql = """
                     DELETE FROM tickets
                     WHERE id = ? AND user_id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, ticketId);
            stmt.setInt(2, userId);
            stmt.executeUpdate();
        }
    }
}
