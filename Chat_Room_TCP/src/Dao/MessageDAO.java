package Dao;


import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;

import Model.Message;
import Model.Room;
import Model.User;

public class MessageDAO {

    public boolean addMessage(Message msg) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, room_id, receiver_id, content, sent_at) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, msg.getSender().getId());
        if (msg.getRoom() != null) {
            stmt.setInt(2, msg.getRoom().getId());
        } else {
            stmt.setNull(2, Types.INTEGER);
        }
        if (msg.getReceiver() != null) {
            stmt.setInt(3, msg.getReceiver().getId());
        } else {
            stmt.setNull(3, Types.INTEGER);
        }
        stmt.setString(4, msg.getContent());
        stmt.setTimestamp(5, Timestamp.valueOf(msg.getSentAt()));
        return stmt.executeUpdate() > 0;
    }

//    public List<Message> getMessagesByRoom(Room room) throws SQLException {
//        String sql = "SELECT * FROM messages WHERE room_id = ?";
//        Connection conn = DBConnection.getConnection();
//        PreparedStatement stmt = conn.prepareStatement(sql);
//        stmt.setInt(1, room.getId());
//        ResultSet rs = stmt.executeQuery();
//        List<Message> list = new ArrayList<>();
//        while (rs.next()) {
//            Message msg = new Message();
//            msg.setId(rs.getInt("id"));
//            msg.setContent(rs.getString("content"));
//            msg.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
//            list.add(msg);
//        }
//        return list;
//    }

    
    public List<Message> getMessagesByRoom(Room room) throws SQLException {
        String sql = "SELECT m.*, u.username as sender_name " +
                    "FROM messages m " +
                    "JOIN users u ON m.sender_id = u.id " +
                    "WHERE m.room_id = ? " +
                    "ORDER BY m.sent_at ASC";
        
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, room.getId());
        ResultSet rs = stmt.executeQuery();
        
        List<Message> list = new ArrayList<>();
        while (rs.next()) {
            Message msg = new Message();
            msg.setId(rs.getInt("id"));
            msg.setContent(rs.getString("content"));
            msg.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
            
            // Tạo User object với thông tin sender
            User sender = new User();
            sender.setId(rs.getInt("sender_id"));
            sender.setUsername(rs.getString("sender_name"));
            msg.setSender(sender);
            
            list.add(msg);
        }
        
        System.out.println("Loaded " + list.size() + " messages from room: " + room.getName());
        return list;
    }
    
    
    public List<Message> getPrivateMessages(User u1, User u2) throws SQLException {
        String sql = "SELECT * FROM messages WHERE (sender_id = ? AND receiver_id = ?) OR (sender_id = ? AND receiver_id = ?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, u1.getId());
        stmt.setInt(2, u2.getId());
        stmt.setInt(3, u2.getId());
        stmt.setInt(4, u1.getId());
        ResultSet rs = stmt.executeQuery();
        List<Message> list = new ArrayList<>();
        while (rs.next()) {
            Message msg = new Message();
            msg.setId(rs.getInt("id"));
            msg.setContent(rs.getString("content"));
            msg.setSentAt(rs.getTimestamp("sent_at").toLocalDateTime());
            list.add(msg);
        }
        return list;
    }
}
