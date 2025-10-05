package Controll;

import java.sql.SQLException;

import Dao.UserDAO;
import Model.User;

public class LoginController {
    private UserDAO userDAO;

    public LoginController() {
        this.userDAO = new UserDAO();
    }

    /**
     * Đăng ký user mới
     * @param username
     * @param password
     * @return true nếu đăng ký thành công, false nếu thất bại
     */
    public boolean register(String username, String password) {
        try {
            // Kiểm tra username đã tồn tại chưa
            User existingUser = userDAO.getUserByUsername(username);
            if (existingUser != null) {
                return false; // Username đã tồn tại
            }

            // Tạo user mới (online = false vì đăng ký chưa có nghĩa là đăng nhập)
            User newUser = new User(0, username, password, false);
            return userDAO.addUser(newUser);

        } catch (SQLException e) {
            System.err.println("Lỗi đăng ký: " + e.getMessage());
            return false;
        }
    }
    /**
     * Kiểm tra username có tồn tại không
     * @param username
     * @return true nếu đã tồn tại, false nếu chưa
     */
    public boolean isUsernameExists(String username) {
        try {
            User user = userDAO.getUserByUsername(username);
            return user != null;
        } catch (SQLException e) {
            System.err.println("Lỗi kiểm tra username: " + e.getMessage());
            return false;
        }
    }
}