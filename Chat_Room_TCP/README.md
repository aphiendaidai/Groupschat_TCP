# Chat Room TCP - Ứng dụng Chat đa người dùng

## 📋 Mô tả
Ứng dụng Chat Room sử dụng TCP Socket với giao diện Java Swing, hỗ trợ đăng ký/đăng nhập và chat đa người dùng.

## 🚀 Tính năng
- ✅ Đăng ký tài khoản mới
- ✅ Đăng nhập với username/password
- ✅ Chat công khai (tất cả mọi người)
- ✅ Chat riêng tư (private message)
- ✅ Hiển thị danh sách người dùng online
- ✅ Lưu trữ tin nhắn trong database MySQL
- ✅ Giao diện thân thiện với Java Swing

## 🛠️ Cài đặt

### 1. Yêu cầu hệ thống
- Java 8 trở lên
- MySQL Server
- Eclipse IDE (khuyến nghị)

### 2. Cài đặt Database
1. Mở MySQL và chạy file `database_setup.sql`:
```sql
mysql -u root -p < database_setup.sql
```

2. Hoặc copy nội dung file `database_setup.sql` và chạy trong MySQL Workbench

### 3. Cấu hình Database
Chỉnh sửa file `src/Dao/DBConnection.java`:
```java
private static final String URL = "jdbc:mysql://localhost:3306/chat_app"; 
private static final String USER = "root"; // Thay đổi nếu cần
private static final String PASSWORD = ""; // Nhập password MySQL
```

### 4. Thêm MySQL Connector
1. Tải MySQL Connector/J từ: https://dev.mysql.com/downloads/connector/j/
2. Thêm file `.jar` vào project:
   - Right-click project → Properties
   - Java Build Path → Libraries → Add External JARs
   - Chọn file mysql-connector-java-x.x.x.jar

## 🎮 Cách sử dụng

### 1. Chạy Server
```bash
# Trong Eclipse: Run as Java Application
# File: src/Controll/ChatServer.java
```

### 2. Chạy Client
```bash
# Trong Eclipse: Run as Java Application  
# File: src/View/LoginView.java
```

### 3. Sử dụng ứng dụng
1. **Đăng ký**: Nhấn "Đăng ký" để tạo tài khoản mới
2. **Đăng nhập**: Nhập username/password và nhấn "Đăng nhập"
3. **Chat**: 
   - Gõ tin nhắn và nhấn Enter hoặc nút "Gửi"
   - Chọn user và nhấn "Chat riêng" để gửi tin nhắn riêng
   - Xem danh sách online ở panel bên phải

## 📁 Cấu trúc Project
```
src/
├── Controll/
│   ├── ChatServer.java          # Server chính
│   ├── ClientHandler.java       # Xử lý từng client
│   └── LoginController.java     # Controller đăng nhập/đăng ký
├── Dao/
│   ├── DBConnection.java        # Kết nối database
│   ├── UserDAO.java            # DAO cho User
│   ├── MessageDAO.java         # DAO cho Message
│   └── RoomDAO.java            # DAO cho Room
├── Model/
│   ├── User.java               # Model User
│   ├── Message.java            # Model Message
│   └── Room.java               # Model Room
└── View/
    ├── LoginView.java          # Giao diện đăng nhập
    ├── RegisterView.java       # Giao diện đăng ký
    └── MainView.java           # Giao diện chat chính
```

## 🔧 Lệnh Chat
- Gõ tin nhắn bình thường: Gửi cho tất cả mọi người
- `/msg username message`: Gửi tin nhắn riêng
- `/online`: Xem danh sách người dùng online

## 🐛 Troubleshooting

### Lỗi kết nối Database
- Kiểm tra MySQL đã chạy chưa
- Kiểm tra username/password trong DBConnection.java
- Kiểm tra database `chat_app` đã tạo chưa

### Lỗi kết nối Server
- Kiểm tra port 12345 có bị chiếm không
- Chạy server trước khi chạy client
- Kiểm tra firewall

### Lỗi MySQL Connector
- Đảm bảo đã thêm mysql-connector-java.jar vào project
- Kiểm tra version Java và MySQL Connector tương thích

## 👥 Tác giả
Dự án Chat Room TCP - Hệ thống chat đa người dùng với Java Swing và MySQL

## 📝 License
MIT License
