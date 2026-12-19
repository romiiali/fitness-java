package gym.model;

import gym.model.enums.BookingStatus;
import gym.model.enums.ClassStatus;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A gym class such as "Morning Yoga". It is led by one trainer, takes place in one room,
 * runs at one or more weekly time slots and keeps the bookings made for it.
 * The status follows the GymClass state diagram.
 */
public class GymClass implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int classId;
    private String title;
    private String description;
    private int maxCapacity;
    private ClassStatus status = ClassStatus.SCHEDULED;
    private Trainer trainer;                                    // "leads" (1)
    private Room room;                                          // "takes place in" (1)
    private final List<Schedule> schedules = new ArrayList<>(); // "runs at" (1..*)
    private final List<Booking> bookings = new ArrayList<>();   // "is for" (0..*)

    public GymClass(int classId, String title, String description, int maxCapacity,
                    Trainer trainer, Room room, Schedule schedule) {
        this.classId = classId;
        update(title, description, maxCapacity);
        this.trainer = trainer;
        schedules.add(schedule);
        setRoom(room); // last, so the room only sees a fully built class
    }

    /** ClassService validates the values first. */
    public void update(String title, String description, int maxCapacity) {
        this.title = title;
        this.description = description;
        this.maxCapacity = maxCapacity;
        updateFullStatus();
    }

    // ---------- seats and bookings ----------

    /** Bookings that hold a seat. */
    public int getConfirmedCount() {
        int count = 0;
        for (Booking b : bookings) {
            if (b.getStatus() == BookingStatus.CONFIRMED) count++;
        }
        return count;
    }

    /** Derived attribute /availableSeats: calculated every time, never stored, so it cannot go out of date. */
    public int getAvailableSeats() { return Math.max(0, maxCapacity - getConfirmedCount()); }

    /** Full when the confirmed bookings reach the capacity. */
    public boolean isFull() { return getConfirmedCount() >= maxCapacity; }

    /** Waitlisted bookings in the order they were made (first come, first served). */
    public List<Booking> getWaitlist() {
        List<Booking> waitlist = new ArrayList<>();
        for (Booking b : bookings) {
            if (b.getStatus() == BookingStatus.WAITLISTED) waitlist.add(b);
        }
        return waitlist;
    }

    /** Adds a new booking. BookingService decides if it is CONFIRMED or WAITLISTED. */
    public void addBooking(Booking b) {
        if (!isActive()) throw new IllegalStateException("This class is " + status.name().toLowerCase() + " and cannot be booked.");
        if (b.getGymClass() != this) throw new IllegalArgumentException("This booking is for another class.");
        if (b.getStatus() == BookingStatus.CONFIRMED && isFull())
            throw new IllegalStateException("No free seat left: the booking must be waitlisted.");
        bookings.add(b);
        updateFullStatus();
    }

    /** Keeps SCHEDULED <-> FULL correct. Called after a booking or the capacity changes. */
    public void updateFullStatus() {
        if (isActive()) status = isFull() ? ClassStatus.FULL : ClassStatus.SCHEDULED;
    }

    // ---------- class state ----------

    /** A class takes bookings and uses its room only while it is SCHEDULED or FULL. */
    public boolean isActive() { return status == ClassStatus.SCHEDULED || status == ClassStatus.FULL; }

    /** SCHEDULED or FULL -> CANCELLED */
    public void cancel() {
        if (!isActive()) throw new IllegalStateException("This class is already " + status.name().toLowerCase() + ".");
        status = ClassStatus.CANCELLED;
    }

    /** SCHEDULED or FULL -> COMPLETED */
    public void complete() {
        if (!isActive()) throw new IllegalStateException("This class is already " + status.name().toLowerCase() + ".");
        status = ClassStatus.COMPLETED;
    }

    // ---------- links ----------

    /** Moves the class to another room and keeps the rooms' own lists in sync. */
    public void setRoom(Room newRoom) {
        if (room != null) room.removeClass(this);
        room = newRoom;
        newRoom.addClass(this);
    }

    public void setTrainer(Trainer trainer) { this.trainer = trainer; }

    /** The main time slot (the forms use one slot per class). */
    public Schedule getSchedule() { return schedules.get(0); }

    /** Replaces the main slot. ClassService checks first that the room and trainer are free. */
    public void setSchedule(Schedule schedule) { schedules.set(0, schedule); }

    /** Adds another weekly slot (the class diagram allows 1..*). */
    public void addSchedule(Schedule schedule) { schedules.add(schedule); }

    public int getClassId() { return classId; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public int getMaxCapacity() { return maxCapacity; }
    public ClassStatus getStatus() { return status; }
    public Trainer getTrainer() { return trainer; }
    public Room getRoom() { return room; }
    public List<Schedule> getSchedules() { return Collections.unmodifiableList(schedules); }
    public List<Booking> getBookings() { return Collections.unmodifiableList(bookings); }

    @Override
    public String toString() { return title; }
}
