package Dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {
    private static final String URL = "jdbc:mysql://localhost:3306/chat_app"; 
    private static final String USER = "root"; // user MySQL
    private static final String PASSWORD = ""; // pass MySQL

    private static Connection connection;

    public static Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }
    
        public static void main(String[] args) {
            Connection conn = null;
            try {
                // Lấy kết nối
                conn = DBConnection.getConnection();
                
                // Kiểm tra trạng thái kết nối
                if (conn != null && !conn.isClosed()) {
                    System.out.println("✅ Kết nối đến MySQL thành công!");
                    System.out.println("Database: " + conn.getMetaData().getDatabaseProductName() 
                                       + " - Version: " + conn.getMetaData().getDatabaseProductVersion());
                } else {
                    System.out.println("❌ Kết nối không thành công (có lỗi xảy ra nhưng không ném ra ngoại lệ SQL).");
                }
                
            } catch (SQLException e) {
                System.out.println("❌ Lỗi kết nối cơ sở dữ liệu!");
                System.out.println("Chi tiết lỗi: " + e.getMessage());
                e.printStackTrace();
                
            } finally {
                // Đóng kết nối để giải phóng tài nguyên
                if (conn != null) {
                    try {
                        conn.close();
                        System.out.println("Đã đóng kết nối.");
                    } catch (SQLException e) {
                        System.err.println("Lỗi khi đóng kết nối:");
                        e.printStackTrace();
                    }
                }
            }
        
    }
    
}
