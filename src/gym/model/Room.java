package gym.model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** A room where classes take place. It knows its classes, so it can say whether it is free at a time slot. */
public class Room implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int roomId;
    private final String roomName;
    private final int capacity;
    private final int floor;
    private final List<GymClass> classes = new ArrayList<>();

    public Room(int roomId, String roomName, int capacity, int floor) {
        this.roomId = roomId;
        this.roomName = roomName;
        this.capacity = capacity;
        this.floor = floor;
    }

    /** True if no running class in this room overlaps the slot. */
    public boolean checkAvailability(Schedule slot) { return checkAvailability(slot, null); }

    /** Same check, but skips one class: a class being edited must not clash with its own old time. */
    public boolean checkAvailability(Schedule slot, GymClass skip) {
        for (GymClass c : classes) {
            if (c == skip || !c.isActive()) continue; // cancelled and completed classes no longer use the room
            for (Schedule s : c.getSchedules()) {
                if (s.overlaps(slot)) return false;
            }
        }
        return true;
    }

    /** Only GymClass.setRoom() calls these, so both sides of the link stay in sync. */
    void addClass(GymClass c) { if (!classes.contains(c)) classes.add(c); }
    void removeClass(GymClass c) { classes.remove(c); }

    public int getRoomId() { return roomId; }
    public String getRoomName() { return roomName; }
    public int getCapacity() { return capacity; }
    public int getFloor() { return floor; }
    public List<GymClass> getClasses() { return Collections.unmodifiableList(classes); }

    @Override
    public String toString() { return roomName; }
}
