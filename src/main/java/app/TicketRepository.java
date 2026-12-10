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
}
