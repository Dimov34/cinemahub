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

    public void insert(Movie m) throws SQLException {
        String sql = """
                     INSERT INTO movies (title, genre, duration_min, age_rating, premiere, description, poster)
                     VALUES (?, ?, ?, ?, ?, ?, ?)
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, m.getTitle());
            stmt.setString(2, m.getGenre());
            stmt.setInt(3, m.getDurationMin());
            stmt.setInt(4, m.getAgeRating());
            stmt.setString(5, m.getPremiere());
            stmt.setString(6, m.getDescription());
            stmt.setString(7, m.getPoster());
            stmt.executeUpdate();
        }
    }

    public void update(int id, Movie m) throws SQLException {
        String sql = """
                     UPDATE movies
                     SET title = ?, genre = ?, duration_min = ?, age_rating = ?,
                         premiere = ?, description = ?, poster = ?
                     WHERE id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, m.getTitle());
            stmt.setString(2, m.getGenre());
            stmt.setInt(3, m.getDurationMin());
            stmt.setInt(4, m.getAgeRating());
            stmt.setString(5, m.getPremiere());
            stmt.setString(6, m.getDescription());
            stmt.setString(7, m.getPoster());
            stmt.setInt(8, id);
            stmt.executeUpdate();
        }
    }

    public boolean hasScreenings(int movieId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM screenings WHERE movie_id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() && rs.getInt(1) > 0;
            }
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM movies WHERE id = ?";
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            stmt.executeUpdate();
        }
    }

    public ArrayList<Movie> loadNow(String genre) throws SQLException {
        String sql = """
                     SELECT id, title, genre, duration_min, age_rating, premiere, description, poster
                     FROM movies
                     WHERE premiere <= date('now') AND (? = '' OR genre = ?)
                     ORDER BY title
                     """;
        return loadByGenre(sql, genre);
    }

    public ArrayList<Movie> loadSoon(String genre) throws SQLException {
        String sql = """
                     SELECT id, title, genre, duration_min, age_rating, premiere, description, poster
                     FROM movies
                     WHERE premiere > date('now') AND (? = '' OR genre = ?)
                     ORDER BY title
                     """;
        return loadByGenre(sql, genre);
    }

    private ArrayList<Movie> loadByGenre(String sql, String genre) throws SQLException {
        ArrayList<Movie> list = new ArrayList<>();
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, genre);
            stmt.setString(2, genre);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(readMovie(rs));
                }
            }
        }
        return list;
    }

    public int secondsToPremiere(int movieId) throws SQLException {
        String sql = """
                     SELECT CAST(strftime('%s', premiere) AS INTEGER)
                          - CAST(strftime('%s', 'now', 'localtime') AS INTEGER)
                     FROM movies
                     WHERE id = ?
                     """;
        try (PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, movieId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    return rs.getInt(1);
                }
                return 0;
            }
        }
    }
}
