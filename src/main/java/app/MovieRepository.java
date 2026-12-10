package app;

import java.sql.*;
import java.util.ArrayList;

public class MovieRepository {

    private final Connection conn;

    public MovieRepository(Connect db) {
        conn = db.getConnection();
    }

    public ArrayList<Movie> loadAll() throws SQLException {
        String sql = """
                     SELECT id, title, genre, duration_min, age_rating, premiere, description, poster
                     FROM movies
                     ORDER BY title
                     """;
        ArrayList<Movie> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(readMovie(rs));
            }
        }
        return list;
    }

    public ArrayList<Movie> search(String text, String genre) throws SQLException {
        String sql = """
                     SELECT id, title, genre, duration_min, age_rating, premiere, description, poster
                     FROM movies
                     WHERE title LIKE ? AND (? = '' OR genre = ?)
                     ORDER BY title
                     """;
        ArrayList<Movie> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, "%" + text + "%");
            stmt.setString(2, genre);
            stmt.setString(3, genre);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(readMovie(rs));
                }
            }
        }
        return list;
    }

    private Movie readMovie(ResultSet rs) throws SQLException {
        return new Movie(rs.getInt("id"), rs.getString("title"), rs.getString("genre"),
                rs.getInt("duration_min"), rs.getInt("age_rating"), rs.getString("premiere"),
                rs.getString("description"), rs.getString("poster"));
    }

    public ArrayList<String> loadGenres() throws SQLException {
        String sql = "SELECT DISTINCT genre FROM movies ORDER BY genre";
        ArrayList<String> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql); ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                list.add(rs.getString("genre"));
            }
        }
        return list;
    }
}
