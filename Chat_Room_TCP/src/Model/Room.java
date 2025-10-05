package Model;

import java.util.ArrayList;
import java.util.List;

public class Room {
    private int id;
    private String name;
    private List<User> participants;

    public Room() {
        participants = new ArrayList<>();
    }

    public Room(int id, String name) {
        this.id = id;
        this.name = name;
        this.participants = new ArrayList<>();
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public List<User> getParticipants() { return participants; }
    public void addParticipant(User user) { participants.add(user); }
    public void removeParticipant(User user) { participants.remove(user); }

    @Override
    public String toString() {
        return "Room: " + name + " (" + participants.size() + " users)";
    }
}
