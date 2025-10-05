package Dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import Model.User;

public class UserDAO {

    public boolean addUser(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password, online) VALUES (?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, user.getUsername());
        stmt.setString(2, user.getPassword());
        stmt.setBoolean(3, user.isOnline());
        return stmt.executeUpdate() > 0;
    }

    public User getUserByUsername(String username) throws SQLException {
        String sql = "SELECT * FROM users WHERE username = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setString(1, username);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getBoolean("online")
            );
        }
        return null;
    }
    
    public User getUserByUser_ID(int user_id) throws SQLException {
        String sql = "SELECT * FROM users WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setInt(1, user_id);
        ResultSet rs = stmt.executeQuery();
        if (rs.next()) {
            return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getBoolean("online")
            );
        }
        return null;
    
    }

    public List<User> getOnlineUsers() throws SQLException {
        String sql = "SELECT * FROM users WHERE online = TRUE";
        Connection conn = DBConnection.getConnection();
        Statement stmt = conn.createStatement();
        ResultSet rs = stmt.executeQuery(sql);
        List<User> list = new ArrayList<>();
        while (rs.next()) {
            list.add(new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getBoolean("online")
            ));
        }
        return list;
    }

//    public void setUserOnline(int id, boolean online) throws SQLException {
//        String sql = "UPDATE users SET online = ? WHERE id = ?";
//        Connection conn = DBConnection.getConnection();
//        PreparedStatement stmt = conn.prepareStatement(sql);
//        stmt.setBoolean(1, online);
//        stmt.setInt(2, id);
//        stmt.executeUpdate();
//    }
    
    public boolean setUserOnline(int userId, boolean online) throws SQLException {
        String sql = "UPDATE users SET online = ? WHERE id = ?";
        Connection conn = DBConnection.getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql);
        stmt.setBoolean(1, online);
        stmt.setInt(2, userId);
        
        int result = stmt.executeUpdate();
        
        // THÊM LOG ĐỂ KIỂM TRA
        System.out.println("setUserOnline called - UserID: " + userId + 
                         ", Online: " + online + 
                         ", Rows affected: " + result);
        
        // Kiểm tra lại trong DB
        String checkSql = "SELECT online FROM users WHERE id = ?";
        PreparedStatement checkStmt = conn.prepareStatement(checkSql);
        checkStmt.setInt(1, userId);
        ResultSet rs = checkStmt.executeQuery();
        if (rs.next()) {
            boolean currentOnline = rs.getBoolean("online");
            System.out.println("After update - UserID: " + userId + 
                             ", Online in DB: " + currentOnline);
        }
        
        return result > 0;
    }
}
