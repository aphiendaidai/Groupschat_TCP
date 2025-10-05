-- Script tạo database cho Chat Room TCP
CREATE DATABASE IF NOT EXISTS chat_app;
USE chat_app;

-- Bảng users
CREATE TABLE IF NOT EXISTS users (
    id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) UNIQUE NOT NULL,
    password VARCHAR(255) NOT NULL,
    online BOOLEAN DEFAULT FALSE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bảng rooms
CREATE TABLE IF NOT EXISTS rooms (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Bảng messages
CREATE TABLE IF NOT EXISTS messages (
    id INT AUTO_INCREMENT PRIMARY KEY,
    sender_id INT NOT NULL,
    room_id INT NULL,
    receiver_id INT NULL,
    content TEXT NOT NULL,
    sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    FOREIGN KEY (sender_id) REFERENCES users(id),
    FOREIGN KEY (room_id) REFERENCES rooms(id),
    FOREIGN KEY (receiver_id) REFERENCES users(id)
);

-- Tạo một số user mẫu để test
INSERT INTO users (username, password, online) VALUES 
('admin', 'admin123', FALSE),
('user1', '123456', FALSE),
('user2', '123456', FALSE),
('test', 'test123', FALSE);

-- Tạo một số room mẫu
INSERT INTO rooms (name) VALUES 
('General'),
('Tech Talk'),
('Random');

-- Hiển thị thông tin
SELECT 'Database setup completed!' as Status;
SELECT COUNT(*) as 'Total Users' FROM users;
SELECT COUNT(*) as 'Total Rooms' FROM rooms;
