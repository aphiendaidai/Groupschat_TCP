package Model;

import java.time.LocalDateTime;

public class Message {
    private int id;
    private User sender;
    private User receiver; // null nếu gửi trong phòng
    private Room room;     // null nếu private chat
    private String content;
    private LocalDateTime sentAt;

    public Message() {}

    public Message(int id, User sender, User receiver, Room room, String content, LocalDateTime sentAt) {
        this.id = id;
        this.sender = sender;
        this.receiver = receiver;
        this.room = room;
        this.content = content;
        this.sentAt = sentAt;
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public User getSender() { return sender; }
    public void setSender(User sender) { this.sender = sender; }

    public User getReceiver() { return receiver; }
    public void setReceiver(User receiver) { this.receiver = receiver; }

    public Room getRoom() { return room; }
    public void setRoom(Room room) { this.room = room; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public LocalDateTime getSentAt() { return sentAt; }
    public void setSentAt(LocalDateTime sentAt) { this.sentAt = sentAt; }

    @Override
    public String toString() {
        return "[" + sentAt + "] " + sender.getUsername() + ": " + content;
    }
}
