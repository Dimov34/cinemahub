package app;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ScreeningRepository {

    private final Connection conn;

    public ScreeningRepository(Connect db) {
        conn = db.getConnection();
    }

    public ArrayList<Screening> loadByDate(String date, int hallId) throws SQLException {
        String sql = """
                     SELECT s.id, s.movie_id, s.hall_id, s.date, s.time, s.price,
                            m.title AS movie_title, h.name AS hall_name, COUNT(t.id) AS sold
                     FROM screenings s
                     JOIN movies m ON m.id = s.movie_id
                     JOIN halls h ON h.id = s.hall_id
                     LEFT JOIN tickets t ON t.screening_id = s.id
                     WHERE s.date = ? AND (? = 0 OR s.hall_id = ?)
                     GROUP BY s.id
                     ORDER BY s.time
                     """;
        ArrayList<Screening> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, date);
            stmt.setInt(2, hallId);
            stmt.setInt(3, hallId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(readScreening(rs));
                }
            }
        }
        return list;
    }

    public ArrayList<Screening> loadByMovie(int movieId) throws SQLException {
        String sql = """
                     SELECT s.id, s.movie_id, s.hall_id, s.date, s.time, s.price,
                            m.title AS movie_title, h.name AS hall_name, COUNT(t.id) AS sold
                     FROM screenings s
                     JOIN movies m ON m.id = s.movie_id
                     JOIN halls h ON h.id = s.hall_id
                     LEFT JOIN tickets t ON t.screening_id = s.id
                     WHERE s.movie_id = ? AND s.date >= date('now')
                     GROUP BY s.id
                     ORDER BY s.date, s.time
                     """;
        ArrayList<Screening> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(readScreening(rs));
                }
            }
        }
        return list;
    }
    
        public String nextDate() throws SQLException {
        String sql = """
                     SELECT COALESCE(MIN(date), date('now'))
                     FROM screenings
                     WHERE date >= date('now')
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql);
                ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return rs.getString(1);
        }
    }

    private Screening readScreening(ResultSet rs) throws SQLException {
        return new Screening(
                rs.getInt("id"),
                rs.getInt("movie_id"),
                rs.getInt("hall_id"),
                rs.getString("date"),
                rs.getString("time"),
                rs.getDouble("price"),
                rs.getString("movie_title"),
                rs.getString("hall_name"),
                rs.getInt("sold"));
    }
}