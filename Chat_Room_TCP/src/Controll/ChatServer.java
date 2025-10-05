package Controll;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import Dao.UserDAO;

public class ChatServer {
    private int port;
    private UserDAO userDAO = new UserDAO();

    // Map quản lý user đang online: username -> ClientHandler
    private Map<String, ClientHandler> onlineUsers = new ConcurrentHashMap<>();

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() {
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server running on port " + port);

            while (true) {
                Socket socket = serverSocket.accept();
                System.out.println("New client connected: " + socket);

                ClientHandler handler = new ClientHandler(socket, this);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // ===== Quản lý user online =====
    public void addOnlineUser(String username, ClientHandler handler) {
        onlineUsers.put(username, handler);
        System.out.println("User added to online list: " + username + " | Total online: " + onlineUsers.size());
    }

    public void removeOnlineUser(String username) {
        onlineUsers.remove(username);
        System.out.println("User removed from online list: " + username + " | Total online: " + onlineUsers.size());
    }

    public Set<String> getOnlineUsernames() {
        return onlineUsers.keySet();
    }

    public ClientHandler getHandlerByUsername(String username) {
        return onlineUsers.get(username);
    }

    // ===== Gửi tin nhắn =====
    public void broadcast(String msg) {
        System.out.println("Broadcasting: " + msg);
        for (ClientHandler handler : onlineUsers.values()) {
            handler.sendMessage(msg);
        }
    }

    public void sendPrivate(String toUser, String msg) {
        ClientHandler handler = onlineUsers.get(toUser);
        if (handler != null) {
            handler.sendMessage(msg);
            System.out.println("Private message sent to " + toUser + ": " + msg);
        } else {
            System.out.println("User not found for private message: " + toUser);
        }
    }

    public void broadcastOnlineUsers() {
        String onlineList = "Online users: " + getOnlineUsernames();
        System.out.println("Broadcasting online users: " + onlineList);
        for (ClientHandler handler : onlineUsers.values()) {
            handler.sendMessage(onlineList);
        }
    }

    public static void main(String[] args) {
        ChatServer server = new ChatServer(12345);
        server.start();
    }
}