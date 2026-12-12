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

    public Screening findConflict(int hallId, String date, String time, int durationMin, int excludeId) throws SQLException {
        String sql = """
                     SELECT s.id, s.movie_id, s.hall_id, s.date, s.time, s.price,
                            m.title AS movie_title, h.name AS hall_name, m.duration_min
                     FROM screenings s
                     JOIN movies m ON m.id = s.movie_id
                     JOIN halls h ON h.id = s.hall_id
                     WHERE s.hall_id = ? AND s.date = ? AND s.id <> ?
                     ORDER BY s.time
                     """;
        int newStart = toMinutes(time);
        int newEnd = newStart + durationMin;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, hallId);
            stmt.setString(2, date);
            stmt.setInt(3, excludeId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int oldStart = toMinutes(rs.getString("time"));
                    int oldEnd = oldStart + rs.getInt("duration_min");
                    if (newStart < oldEnd && oldStart < newEnd) {
                        return new Screening(rs.getInt("id"), rs.getInt("movie_id"), rs.getInt("hall_id"),
                                rs.getString("date"), rs.getString("time"), rs.getDouble("price"),
                                rs.getString("movie_title"), rs.getString("hall_name"), 0);
                    }
                }
            }
        }
        return null;
    }

    public void insert(Screening s) throws SQLException {
        String sql = """
                     INSERT INTO screenings (movie_id, hall_id, date, time, price)
                     VALUES (?, ?, ?, ?, ?)
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, s.getMovieId());
            stmt.setInt(2, s.getHallId());
            stmt.setString(3, s.getDate());
            stmt.setString(4, s.getTime());
            stmt.setDouble(5, s.getPrice());
            stmt.executeUpdate();
        }
    }
    
        public void update(Screening s) throws SQLException {
        String sql = """
                     UPDATE screenings
                     SET movie_id = ?, hall_id = ?, date = ?, time = ?, price = ?
                     WHERE id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, s.getMovieId());
            stmt.setInt(2, s.getHallId());
            stmt.setString(3, s.getDate());
            stmt.setString(4, s.getTime());
            stmt.setDouble(5, s.getPrice());
            stmt.setInt(6, s.getId());
            stmt.executeUpdate();
        }
    }

    public void delete(int id) throws SQLException {
        String sql = """
                     DELETE FROM screenings
                     WHERE id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public boolean hasTickets(int screeningId) throws SQLException {
        String sql = """
                     SELECT COUNT(*)
                     FROM tickets
                     WHERE screening_id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, screeningId);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    public String[] dateRange() throws SQLException {
        String sql = """
                     SELECT COALESCE(MIN(date), date('now')) AS first_date,
                            COALESCE(MAX(date), date('now')) AS last_date
                     FROM screenings
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            rs.next();
            return new String[]{rs.getString("first_date"), rs.getString("last_date")};
        }
    }

    public ArrayList<Object[]> salesByMovie(String from, String to) throws SQLException {
        String sql = """
                     SELECT m.title AS title,
                            COUNT(DISTINCT s.id) AS screenings_count,
                            COUNT(t.id) AS sold,
                            IFNULL(SUM(t.price), 0) AS revenue
                     FROM screenings s
                     JOIN movies m ON m.id = s.movie_id
                     LEFT JOIN tickets t ON t.screening_id = s.id
                     WHERE s.date BETWEEN ? AND ?
                     GROUP BY m.id
                     ORDER BY revenue DESC, m.title
                     """;
        ArrayList<Object[]> rows = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, from);
            stmt.setString(2, to);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    rows.add(new Object[]{rs.getString("title"), rs.getInt("screenings_count"),
                        rs.getInt("sold"), rs.getDouble("revenue")});
                }
            }
        }
        return rows;
    }
    
    public ArrayList<Object[]> occupancyByHall(String from, String to) throws SQLException {
        String sql = """
                     SELECT h.name AS name,
                            h.rows_count * h.seats_per_row AS seats,
                            COUNT(DISTINCT s.id) AS screenings_count,
                            COUNT(t.id) AS sold
                     FROM halls h
                     LEFT JOIN screenings s ON s.hall_id = h.id AND s.date BETWEEN ? AND ?
                     LEFT JOIN tickets t ON t.screening_id = s.id
                     GROUP BY h.id
                     ORDER BY h.id
                     """;
        ArrayList<Object[]> rows = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, from);
            stmt.setString(2, to);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    int seats = rs.getInt("seats");
                    int screenings = rs.getInt("screenings_count");
                    int sold = rs.getInt("sold");
                    double percent = 0;
                    if (screenings > 0 && seats > 0) {
                        percent = sold * 100.0 / (screenings * seats);
                    }
                    rows.add(new Object[]{rs.getString("name"), seats, screenings, sold, percent});
                }
            }
        }
        return rows;
    }

    public double totalRevenue(String from, String to) throws SQLException {
        String sql = """
                     SELECT IFNULL(SUM(t.price), 0) AS total
                     FROM tickets t
                     JOIN screenings s ON s.id = t.screening_id
                     WHERE s.date BETWEEN ? AND ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, from);
            stmt.setString(2, to);
            try (ResultSet rs = stmt.executeQuery()) {
                rs.next();
                return rs.getDouble("total");
            }
        }
    }

    private int toMinutes(String time) {
        String[] parts = time.split(":");
        return Integer.parseInt(parts[0]) * 60 + Integer.parseInt(parts[1]);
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