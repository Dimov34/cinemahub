package app;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class ScreeningRepository {

    private final Connect db;

    public ScreeningRepository(Connect db) {
        this.db = db;
    }

    public ArrayList<Screening> loadByDate(String date, int hallId) {
        ArrayList<Screening> list = new ArrayList<>();
        String sql = "SELECT s.id, s.movie_id, s.hall_id, s.date, s.time, s.price, "
                + "m.title AS movie_title, h.name AS hall_name, COUNT(t.id) AS sold "
                + "FROM screenings s "
                + "JOIN movies m ON m.id = s.movie_id "
                + "JOIN halls h ON h.id = s.hall_id "
                + "LEFT JOIN tickets t ON t.screening_id = s.id "
                + "WHERE s.date = ? AND (? = 0 OR s.hall_id = ?) "
                + "GROUP BY s.id "
                + "ORDER BY s.time";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setString(1, date);
            ps.setInt(2, hallId);
            ps.setInt(3, hallId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readScreening(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Грешка при зареждане на прожекциите: " + ex.getMessage());
        }
        return list;
    }
    
    public ArrayList<Screening> loadByMovie(int movieId) {
        ArrayList<Screening> list = new ArrayList<>();
        String sql = "SELECT s.id, s.movie_id, s.hall_id, s.date, s.time, s.price, "
                + "m.title AS movie_title, h.name AS hall_name, COUNT(t.id) AS sold "
                + "FROM screenings s "
                + "JOIN movies m ON m.id = s.movie_id "
                + "JOIN halls h ON h.id = s.hall_id "
                + "LEFT JOIN tickets t ON t.screening_id = s.id "
                + "WHERE s.movie_id = ? AND s.date >= date('now') "
                + "GROUP BY s.id "
                + "ORDER BY s.date, s.time";
        try (PreparedStatement ps = db.getConnection().prepareStatement(sql)) {
            ps.setInt(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(readScreening(rs));
                }
            }
        } catch (SQLException ex) {
            System.err.println("Грешка при зареждане на прожекциите на филма: " + ex.getMessage());
        }
        return list;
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
