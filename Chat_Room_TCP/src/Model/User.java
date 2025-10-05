package Model;


public class User {
    private int id;
    private String username;
    private String password; // có thể hash sau này
    private boolean online;

    public User() {}

    public User(int id, String username, String password, boolean online) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.online = online;
    }

    // Getter & Setter
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    public boolean isOnline() { return online; }
    public void setOnline(boolean online) { this.online = online; }

    @Override
    public String toString() {
        return username + (online ? " (online)" : " (offline)");
    }
}
