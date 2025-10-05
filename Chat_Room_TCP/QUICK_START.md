# 🚀 Hướng dẫn chạy nhanh Chat Room TCP

## ⚡ Bước 1: Chuẩn bị Database
```sql
-- Chạy trong MySQL
mysql -u root -p < database_setup.sql
```

## ⚡ Bước 2: Chạy Server
1. Mở Eclipse
2. Import project Chat_Room_TCP
3. Right-click `src/Controll/ChatServer.java` → Run As → Java Application
4. Server sẽ chạy trên port 12345

## ⚡ Bước 3: Chạy Client
1. Right-click `src/View/LoginView.java` → Run As → Java Application
2. Giao diện đăng nhập sẽ hiện ra

## ⚡ Bước 4: Test ứng dụng
1. **Đăng ký tài khoản mới:**
   - Nhấn "Đăng ký"
   - Nhập username/password
   - Nhấn "Đăng ký"

2. **Đăng nhập:**
   - Nhập username/password
   - Nhấn "Đăng nhập"

3. **Chat:**
   - Gõ tin nhắn và nhấn Enter
   - Chọn user để chat riêng
   - Xem danh sách online

## 🔧 Tài khoản mẫu
- Username: `admin` / Password: `admin123`
- Username: `user1` / Password: `123456`
- Username: `test` / Password: `test123`

## ❗ Lưu ý
- Chạy Server trước khi chạy Client
- Đảm bảo MySQL đã chạy
- Port 12345 phải trống
