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
}
