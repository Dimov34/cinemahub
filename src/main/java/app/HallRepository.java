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
}
