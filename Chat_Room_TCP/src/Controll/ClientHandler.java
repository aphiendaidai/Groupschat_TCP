package Controll;

import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

import Dao.MessageDAO;
import Dao.RoomDAO;
import Dao.UserDAO;
import Model.Message;
import Model.Room;
import Model.User;

public class ClientHandler implements Runnable {
    private Socket socket;
    private ChatServer server;
    private DataInputStream in;
    private DataOutputStream out;
    private String username;
    private int userId;
    private UserDAO userDAO = new UserDAO();
    private MessageDAO messageDAO= new MessageDAO();
    private RoomDAO roomDAO = new RoomDAO();
    private Room defaultRoom; // Room mặc định cho chat công khai

    public ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    @Override
    public void run() {
        try {
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());

            username = in.readUTF();
            String password = in.readUTF();

            User user = userDAO.getUserByUsername(username);
            
            if (user != null && user.getPassword().equals(password)) {
                if (user.isOnline()) {
                    out.writeUTF("Login failed: User already logged in from another location!");
                    socket.close();
                    return;
                }
                
                userId = user.getId();
                out.writeUTF("Login success!");
                
                userDAO.setUserOnline(userId, true);
//                userDAO.setUserOnline(userId, true);
                
                

                defaultRoom = getOrCreateDefaultRoom();


                server.addOnlineUser(username, this);
                
                // Thông báo user joined
                server.broadcast("User " + username + " joined the chat.");
                
                // Gửi danh sách online cho client vừa login
                sendMessage("Online users: " + server.getOnlineUsernames());
                
                // GỬI LỊCH SỬ TIN NHẮN CỦA ROOM
                sendChatHistory();
                
                // Gửi danh sách online cập nhật cho tất cả client
                server.broadcastOnlineUsers();
                
                // Vòng lặp nhận tin nhắn
                String msg;
                while (true) {
                    msg = in.readUTF();

                    if (msg.startsWith("/msg")) {
                        // Tin nhắn riêng: /msg targetUser message...
                        String[] parts = msg.split(" ", 3);
                        if (parts.length >= 3) {
                        	 String targetUsername = parts[1];
                             String content = parts[2];
                             savePrivateMessage(targetUsername, content);
                             
                             server.sendPrivate(targetUsername, "[PM from " + username + "]: " + content);
                             
                             // Gửi lại cho người gửi để xác nhận
                             sendMessage("[PM to " + targetUsername + "]: " + content);
                        }
                    } else if (msg.equals("/online")) {
                        savePublicMessage(msg);

                        sendMessage("Online users: " + server.getOnlineUsernames());
                    } else {
                        // Tin nhắn công khai
                        server.broadcast(username + ": " + msg);
                        savePublicMessage(msg);

                    }
                }
            } else {
                out.writeUTF("Login failed: Invalid username or password!");
                socket.close();
            }
        } catch (IOException | SQLException e) {
            System.err.println("Error in ClientHandler for " + username + ": " + e.getMessage());
        } finally {
            cleanup();
        }
    }

    private void cleanup() {
        if (username != null) {
            try {
                if (userId > 0) {
                    userDAO.setUserOnline(userId, false);
                }
            } catch (SQLException e) {
                System.err.println("Error setting user offline: " + e.getMessage());
            }
            
            server.removeOnlineUser(username);
            
            server.broadcast("User " + username + " left the chat.");
            
            server.broadcastOnlineUsers();
        }
        
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            System.err.println("Error closing socket: " + e.getMessage());
        }
    }

    public void sendMessage(String msg) {
        try {
            out.writeUTF(msg);
        } catch (IOException e) {
            System.err.println("Error sending message to " + username + ": " + e.getMessage());
        }
    }
    
    private Room getOrCreateDefaultRoom() {
        try {
            // Kiểm tra xem room "General" đã tồn tại chưa
            List<Room> rooms = roomDAO.getAllRooms();
            for (Room room : rooms) {
                if (room.getName().equals("General")) {
                    System.out.println("Found existing General room: ID=" + room.getId());
                    return room;
                }
            }
            
            // Nếu chưa có, tạo mới
            Room newRoom = new Room(0, "General");
            roomDAO.addRoom(newRoom);
            System.out.println("Created new General room");
            
            // Lấy lại để có ID
            rooms = roomDAO.getAllRooms();
            for (Room room : rooms) {
                if (room.getName().equals("General")) {
                    return room;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting/creating default room: " + e.getMessage());
        }
        return null;
    }
    
    private void savePublicMessage(String content) {
        try {
            User sender = userDAO.getUserByUser_ID(userId);
            if (sender != null && defaultRoom != null) {
                Message message = new Message();
                message.setSender(sender);
                message.setRoom(defaultRoom);
                message.setReceiver(null); // Không có receiver (công khai)
                message.setContent(content);
                message.setSentAt(LocalDateTime.now());
                
                boolean saved = messageDAO.addMessage(message);
                System.out.println("Public message saved to DB: " + saved + " | From: " + username + " | Content: " + content);
            }
        } catch (SQLException e) {
            System.err.println("Error saving public message: " + e.getMessage());
        }
    }
    
    private void savePrivateMessage(String targetUsername, String content) {
        try {
            User sender = userDAO.getUserByUser_ID(userId);
            User receiver = userDAO.getUserByUsername(targetUsername);
            
            if (sender != null && receiver != null) {
                Message message = new Message();
                message.setSender(sender);
                message.setReceiver(receiver);
                message.setRoom(null); // Không có room (private)
                message.setContent(content);
                message.setSentAt(LocalDateTime.now());
                
                boolean saved = messageDAO.addMessage(message);
                System.out.println("Private message saved to DB: " + saved + " | From: " + username + " | To: " + targetUsername);
            } else {
                System.err.println("Cannot save private message: sender or receiver not found");
            }
        } catch (SQLException e) {
            System.err.println("Error saving private message: " + e.getMessage());
        }
    }
    
    private void sendChatHistory() {
        try {
            if (defaultRoom != null) {
                List<Message> history = messageDAO.getMessagesByRoom(defaultRoom);
                
                if (history.isEmpty()) {
                    sendMessage("[HISTORY] Chưa có tin nhắn nào trong phòng chat.");
                } else {
                    sendMessage("[HISTORY] === Lịch sử tin nhắn ===");
                    
                    // Giới hạn chỉ lấy 50 tin nhắn gần nhất
                    int startIndex = Math.max(0, history.size() - 50);
                    for (int i = startIndex; i < history.size(); i++) {
                        Message msg = history.get(i);
                        
                        // Lấy thông tin sender
                        User sender = userDAO.getUserByUser_ID(msg.getSender().getId());
                        if (sender != null) {
                            // Format: [HH:mm] username: content
                            String timeStr = msg.getSentAt().format(
                                java.time.format.DateTimeFormatter.ofPattern("HH:mm")
                            );
                            sendMessage("[HISTORY] [" + timeStr + "] " + sender.getUsername() + ": " + msg.getContent());
                        }
                    }
                    
                    sendMessage("[HISTORY] === Hết lịch sử ===");
                }
            }
        } catch (SQLException e) {
            System.err.println("Error sending chat history: " + e.getMessage());
            sendMessage("[HISTORY] Không thể tải lịch sử tin nhắn.");
        }
    }
}