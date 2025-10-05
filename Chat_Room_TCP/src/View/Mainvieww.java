package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.net.Socket;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollBar;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.SwingUtilities;

import Model.User;

public class Mainvieww extends JFrame {
    private User currentUser;
    private Socket socket;
    private DataInputStream in;
    private DataOutputStream out;
    private LoginView loginView;
    
    private ChatBubblePanel chatPanel; 
    private JScrollPane chatScrollPane;
    private JTextField messageField;
    private JButton sendButton;
    private JButton privateButton;
    private JList<String> onlineUsersList;
    private DefaultListModel<String> onlineUsersModel;
    private JLabel statusLabel;
    private JLabel onlineTitleLabel;
    
    private DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
    
    public Mainvieww(User user, LoginView loginView) {
        this.currentUser = user;
        this.loginView = loginView;
        initializeComponents();
        setupLayout();
        setupEventHandlers();
        connectToServer();
    }
    
    private void initializeComponents() {
        setTitle("Chat Room - " + currentUser.getUsername());
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        // Chat panel với bubbles
        chatPanel = new ChatBubblePanel();
        chatScrollPane = new JScrollPane(chatPanel);
        chatScrollPane.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        chatScrollPane.setBorder(BorderFactory.createTitledBorder("Tin nhắn"));
        
        // Message input
        messageField = new JTextField();
        messageField.setFont(new Font("Arial", Font.PLAIN, 14));
        
        sendButton = new JButton("Gửi");
        sendButton.setBackground(new Color(0, 123, 255));
        sendButton.setForeground(Color.WHITE);
        sendButton.setFocusPainted(false);
        
        privateButton = new JButton("Chat riêng");
        privateButton.setBackground(new Color(40, 167, 69));
        privateButton.setForeground(Color.WHITE);
        privateButton.setFocusPainted(false);
        
        onlineUsersModel = new DefaultListModel<>();
        onlineUsersList = new JList<>(onlineUsersModel);
        onlineUsersList.setFont(new Font("Arial", Font.PLAIN, 12));
        onlineUsersList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        
        statusLabel = new JLabel("Đang kết nối...");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setForeground(Color.BLUE);
        
        onlineTitleLabel = new JLabel("Người dùng online (0)", JLabel.CENTER);
        onlineTitleLabel.setFont(new Font("Arial", Font.BOLD, 12));
        onlineTitleLabel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
    }
    
    private void setupLayout() {
        setLayout(new BorderLayout());
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(chatScrollPane, BorderLayout.CENTER);
        
        // Message input panel
        JPanel inputPanel = new JPanel(new BorderLayout(5, 5));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));
        inputPanel.add(messageField, BorderLayout.CENTER);
        inputPanel.add(sendButton, BorderLayout.EAST);
        mainPanel.add(inputPanel, BorderLayout.SOUTH);
        
        // Right panel for online users
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setPreferredSize(new Dimension(200, 0));
        rightPanel.add(onlineTitleLabel, BorderLayout.NORTH);
        
        JScrollPane usersScrollPane = new JScrollPane(onlineUsersList);
        rightPanel.add(usersScrollPane, BorderLayout.CENTER);
        
        JPanel rightButtonPanel = new JPanel(new FlowLayout());
        rightButtonPanel.add(privateButton);
        rightPanel.add(rightButtonPanel, BorderLayout.SOUTH);
        
        // Status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.add(statusLabel);
        
        add(mainPanel, BorderLayout.CENTER);
        add(rightPanel, BorderLayout.EAST);
        add(statusPanel, BorderLayout.SOUTH);
    }
    
    private void setupEventHandlers() {
        sendButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });
        
        messageField.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendMessage();
            }
        });
        
        privateButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                sendPrivateMessage();
            }
        });
        
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                handleDisconnect();
            }
        });
    }
    
    private void connectToServer() {
        try {
            socket = new Socket("localhost", 12345);
            
            in = new DataInputStream(socket.getInputStream());
            out = new DataOutputStream(socket.getOutputStream());
            
            out.writeUTF(currentUser.getUsername());
            out.writeUTF(currentUser.getPassword());
            
            String response = in.readUTF();
            if (response.equals("Login success!")) {
                statusLabel.setText("Đã kết nối - " + currentUser.getUsername());
                statusLabel.setForeground(Color.GREEN);
                
                setVisible(true);
                if (loginView != null) {
                    loginView.dispose();
                }
                
                // Đọc danh sách online users
                String onlineUsers = in.readUTF();
                updateOnlineUsers(onlineUsers);
                
                startMessageReader();
            } else {
                JOptionPane.showMessageDialog(null, 
                    "Đăng nhập thất bại: " + response, 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
                
                if (loginView != null) {
                    loginView.setVisible(true);
                }
                dispose();
            }
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null, 
                "Không thể kết nối đến server: " + e.getMessage(), 
                "Lỗi kết nối", JOptionPane.ERROR_MESSAGE);
            
            if (loginView != null) {
                loginView.setVisible(true);
            }
            dispose();
        }
    }
    
    private void startMessageReader() {
        Thread readerThread = new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    while (true) {
                        String message = in.readUTF();
                        System.out.println("Received: " + message);
                        
                        if (message.startsWith("Online users: ")) {
                            updateOnlineUsers(message);
                        } else if (message.startsWith("[HISTORY]")) {
                            handleHistoryMessage(message);
                        } else {
                            handleChatMessage(message);
                        }
                    }
                } catch (IOException e) {
                    SwingUtilities.invokeLater(new Runnable() {
                        @Override
                        public void run() {
                            statusLabel.setText("Mất kết nối");
                            statusLabel.setForeground(Color.RED);
                        }
                    });
                }
            }
        });
        readerThread.setDaemon(true);
        readerThread.start();
    }
    
    private void handleHistoryMessage(String message) {
        String content = message.substring("[HISTORY] ".length());
        
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (content.startsWith("===") || content.startsWith("Chưa có")) {
                    // Tin nhắn hệ thống
                    chatPanel.addSystemMessage(content);
                } else if (content.contains("[") && content.contains("]")) {
                    // Format: [HH:mm] username: content
                    parseAndDisplayMessage(content, true);
                }
                scrollToBottom();
            }
        });
    }
    
    private void handleChatMessage(String message) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                if (message.startsWith("User ") && (message.contains("joined") || message.contains("left"))) {
                    // Tin nhắn hệ thống
                    chatPanel.addSystemMessage(message);
                } else if (message.startsWith("[PM from ") || message.startsWith("[PM to ")) {
                    // Private message
                    chatPanel.addSystemMessage(message);
                } else {
                    // Tin nhắn thông thường: username: content
                    parseAndDisplayMessage(message, false);
                }
                scrollToBottom();
            }
        });
    }
    
    private void parseAndDisplayMessage(String message, boolean isHistory) {
        String time = getCurrentTime();
        
        if (isHistory && message.contains("[") && message.contains("]")) {
            // Lịch sử: [14:30] username: content
            int timeEnd = message.indexOf("]");
            time = message.substring(1, timeEnd);
            message = message.substring(timeEnd + 2);
        }
        
        if (message.contains(": ")) {
            String[] parts = message.split(": ", 2);
            String username = parts[0];
            String content = parts[1];
            
            if (username.equals(currentUser.getUsername())) {
                // Tin nhắn của mình - bên phải
                chatPanel.addMessageRight(content, time);
            } else {
                // Tin nhắn người khác - bên trái
                chatPanel.addMessageLeft(username, content, time);
            }
        }
    }
    
    private void sendMessage() {
        String message = messageField.getText().trim();
        if (!message.isEmpty()) {
            try {
                out.writeUTF(message);
                messageField.setText("");
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "Không thể gửi tin nhắn: " + e.getMessage(), 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void sendPrivateMessage() {
        String selectedUser = onlineUsersList.getSelectedValue();
        if (selectedUser == null) {
            JOptionPane.showMessageDialog(this, 
                "Vui lòng chọn người dùng để gửi tin nhắn riêng!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        if (selectedUser.equals(currentUser.getUsername())) {
            JOptionPane.showMessageDialog(this, 
                "Không thể gửi tin nhắn riêng cho chính mình!", 
                "Lỗi", JOptionPane.ERROR_MESSAGE);
            return;
        }
        
        String message = JOptionPane.showInputDialog(this, 
            "Nhập tin nhắn gửi đến " + selectedUser + ":", 
            "Tin nhắn riêng", JOptionPane.QUESTION_MESSAGE);
        
        if (message != null && !message.trim().isEmpty()) {
            try {
                out.writeUTF("/msg " + selectedUser + " " + message);
            } catch (IOException e) {
                JOptionPane.showMessageDialog(this, 
                    "Không thể gửi tin nhắn riêng: " + e.getMessage(), 
                    "Lỗi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void updateOnlineUsers(String onlineUsers) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                onlineUsersModel.clear();
                
                if (onlineUsers.startsWith("Online users: ")) {
                    String users = onlineUsers.substring("Online users: ".length()).trim();
                    
                    if (!users.equals("[]") && !users.isEmpty()) {
                        users = users.replace("[", "").replace("]", "");
                        String[] userArray = users.split(",");
                        
                        for (String user : userArray) {
                            String trimmedUser = user.trim();
                            if (!trimmedUser.isEmpty()) {
                                onlineUsersModel.addElement(trimmedUser);
                            }
                        }
                    }
                }
                
                int count = onlineUsersModel.getSize();
                onlineTitleLabel.setText("Người dùng online (" + count + ")");
            }
        });
    }
    
    private void scrollToBottom() {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                JScrollBar vertical = chatScrollPane.getVerticalScrollBar();
                vertical.setValue(vertical.getMaximum());
            }
        });
    }
    
    private String getCurrentTime() {
        return LocalDateTime.now().format(timeFormatter);
    }
    
    private void handleDisconnect() {
        int option = JOptionPane.showConfirmDialog(this,
            "Bạn có chắc muốn thoát?",
            "Xác nhận",
            JOptionPane.YES_NO_OPTION);
        
        if (option == JOptionPane.YES_OPTION) {
            dispose();
        }
    }
    
    @Override
    public void dispose() {
        try {
            if (socket != null && !socket.isClosed()) {
                socket.close();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
        super.dispose();
        System.exit(0);
    }
}