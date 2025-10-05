package View;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextArea;

public class ChatBubblePanel extends JPanel {
    
    public ChatBubblePanel() {
        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));
        setBackground(Color.WHITE);
    }
    
    /**
     * Thêm tin nhắn của người khác (bên trái)
     */
    public void addMessageLeft(String username, String message, String time) {
        JPanel messagePanel = createMessagePanel(username, message, time, false);
        add(messagePanel);
        add(Box.createVerticalStrut(5));
        revalidate();
        repaint();
    }
    
    /**
     * Thêm tin nhắn của mình (bên phải)
     */
    public void addMessageRight(String message, String time) {
        JPanel messagePanel = createMessagePanel("Bạn", message, time, true);
        add(messagePanel);
        add(Box.createVerticalStrut(5));
        revalidate();
        repaint();
    }
    
    /**
     * Thêm tin nhắn hệ thống (giữa)
     */
    public void addSystemMessage(String message) {
        JPanel systemPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        systemPanel.setBackground(Color.WHITE);
        
        JLabel label = new JLabel(message);
        label.setFont(new Font("Arial", Font.ITALIC, 11));
        label.setForeground(Color.GRAY);
        systemPanel.add(label);
        
        add(systemPanel);
        add(Box.createVerticalStrut(3));
        revalidate();
        repaint();
    }
    
    /**
     * Tạo bubble tin nhắn
     */
    private JPanel createMessagePanel(String username, String message, String time, boolean isOwn) {
        JPanel container = new JPanel();
        container.setLayout(new BoxLayout(container, BoxLayout.X_AXIS));
        container.setBackground(Color.WHITE);
        
        // Panel chứa bubble
        JPanel bubblePanel = new JPanel();
        bubblePanel.setLayout(new BorderLayout());
        bubblePanel.setMaximumSize(new Dimension(400, Integer.MAX_VALUE));
        
        // Màu sắc
        Color bgColor = isOwn ? new Color(0, 123, 255) : new Color(230, 230, 230);
        Color textColor = isOwn ? Color.WHITE : Color.BLACK;
        
        bubblePanel.setBackground(bgColor);
        bubblePanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));
        
        // Nội dung
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(bgColor);
        
        // Username (không hiện nếu là tin nhắn của mình)
        if (!isOwn) {
            JLabel usernameLabel = new JLabel(username);
            usernameLabel.setFont(new Font("Arial", Font.BOLD, 12));
            usernameLabel.setForeground(new Color(0, 100, 200));
            usernameLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
            contentPanel.add(usernameLabel);
            contentPanel.add(Box.createVerticalStrut(3));
        }
        
        // Message text với word wrap
        JTextArea messageArea = new JTextArea(message);
        messageArea.setEditable(false);
        messageArea.setLineWrap(true);
        messageArea.setWrapStyleWord(true);
        messageArea.setFont(new Font("Arial", Font.PLAIN, 13));
        messageArea.setForeground(textColor);
        messageArea.setBackground(bgColor);
        messageArea.setBorder(null);
        messageArea.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(messageArea);
        
        // Time
        JLabel timeLabel = new JLabel(time);
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        timeLabel.setForeground(isOwn ? new Color(220, 220, 220) : Color.GRAY);
        timeLabel.setAlignmentX(Component.LEFT_ALIGNMENT);
        contentPanel.add(Box.createVerticalStrut(2));
        contentPanel.add(timeLabel);
        
        bubblePanel.add(contentPanel, BorderLayout.CENTER);
        
        // Bo tròn góc
        bubblePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(bgColor, 0),
            BorderFactory.createEmptyBorder(8, 12, 8, 12)
        ));
        
        // Căn trái hoặc phải
        if (isOwn) {
            container.add(Box.createHorizontalGlue());
            container.add(bubblePanel);
        } else {
            container.add(bubblePanel);
            container.add(Box.createHorizontalGlue());
        }
        
        return container;
    }
    
    /**
     * Xóa tất cả tin nhắn
     */
    public void clearMessages() {
        removeAll();
        revalidate();
        repaint();
    }
}