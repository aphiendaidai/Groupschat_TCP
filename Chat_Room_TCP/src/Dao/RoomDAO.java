package Dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Model.Room;

public class RoomDAO {

    public boolean addRoom(Room room) throws SQLException {
        String sql = "INSERT INTO rooms (room_name ) VALUES (?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, room.getName());
        return stmt.executeUpdate() > 0;
    }

    public List<Room> getAllRooms() throws SQLException {
        String sql = "SELECT * FROM rooms";
        Connection conn = DBConnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        List<Room> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new Room(rs.getInt("id"), rs.getString("room_name")));
        }
        return list;
    }

    public Room getRoomById(int id) throws SQLException {
        String sql = "SELECT * FROM rooms WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, id);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return new Room(rs.getInt("id"), rs.getString("room_name"));
        }
        return null;
    }
}
