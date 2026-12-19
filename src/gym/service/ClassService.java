package gym.service;

import gym.data.DataStore;
import gym.model.Booking;
import gym.model.GymClass;
import gym.model.Room;
import gym.model.Schedule;
import gym.model.Trainer;
import gym.util.Validator;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.Comparator;
import java.util.List;

/** Class management for the admin and trainers: create, edit, cancel and complete classes. */
public class ClassService {
    private final DataStore store = DataStore.getInstance();
    private final NotificationService notifications = new NotificationService();
    private final BookingService bookings = new BookingService();

    /** Every class table is sorted by day, then start time. */
    private static final Comparator<GymClass> BY_TIME = Comparator
            .comparing((GymClass c) -> c.getSchedule().getDayOfWeek())
            .thenComparing(c -> c.getSchedule().getStartTime());

    public List<GymClass> getAll() { return store.getGymClasses().stream().sorted(BY_TIME).toList(); }

    public List<GymClass> getByTrainer(Trainer trainer) {
        return store.getGymClasses().stream().filter(c -> c.getTrainer() == trainer).sorted(BY_TIME).toList();
    }

    /** Classes members can book: SCHEDULED or FULL (a full class still takes waiting-list bookings). */
    public List<GymClass> getBookable() {
        return store.getGymClasses().stream().filter(GymClass::isActive).sorted(BY_TIME).toList();
    }

    /** The gym's rooms. Three default rooms are created the first time. */
    public List<Room> getRooms() {
        if (store.getRooms().isEmpty()) {
            store.getRooms().add(new Room(store.nextId(), "Studio A", 20, 1));
            store.getRooms().add(new Room(store.nextId(), "Studio B", 15, 1));
            store.getRooms().add(new Room(store.nextId(), "Spin Room", 12, 2));
            store.save();
        }
        return store.getRooms();
    }

    /** Creates a class. Rejects it if the room or the trainer is already busy at an overlapping time. */
    public GymClass create(String title, String description, Trainer trainer, Room room,
                           DayOfWeek day, LocalTime start, LocalTime end, String capacity) {
        String t = Validator.required(title, "Title");
        int cap = Validator.positiveInt(capacity, "Capacity");
        checkChosen(trainer, room);
        Schedule slot = new Schedule(store.nextId(), day, start, end);
        checkFits(room, cap, slot, trainer, null);

        GymClass c = new GymClass(store.nextId(), t, trimOrEmpty(description), cap, trainer, room, slot);
        store.getGymClasses().add(c);
        store.save();
        return c;
    }

    /** Edits a class. Booked members are told when the time or room changes. */
    public void update(GymClass c, String title, String description, Trainer trainer, Room room,
                       DayOfWeek day, LocalTime start, LocalTime end, String capacity) {
        if (c == null) throw new IllegalArgumentException("Select a class.");
        if (!c.isActive()) throw new IllegalArgumentException("Only scheduled or full classes can be edited.");
        String t = Validator.required(title, "Title");
        int cap = Validator.positiveInt(capacity, "Capacity");
        checkChosen(trainer, room);
        if (cap < c.getConfirmedCount())
            throw new IllegalArgumentException("Capacity cannot be lower than the " + c.getConfirmedCount() + " confirmed bookings.");
        Schedule old = c.getSchedule();
        Schedule slot = new Schedule(old.getScheduleId(), day, start, end);
        checkFits(room, cap, slot, trainer, c);

        boolean moved = c.getRoom() != room || day != old.getDayOfWeek()
                || !start.equals(old.getStartTime()) || !end.equals(old.getEndTime());
        c.update(t, trimOrEmpty(description), cap);
        c.setTrainer(trainer);
        c.setRoom(room);
        c.setSchedule(slot);
        bookings.fillFreeSeats(c); // a bigger capacity confirms people from the waiting list
        if (moved) notifyBooked(c, "Class " + t + " now runs " + slot + " in " + room + ".");
        store.save();
    }

    /** Cancels the class and every booking in it, and tells the booked members. */
    public void cancel(GymClass c) {
        if (c == null) throw new IllegalArgumentException("Select a class.");
        c.cancel();
        for (Booking b : c.getBookings()) {
            if (b.isActive()) {
                b.cancel();
                notifications.send(b.getMember(), "Class cancelled: " + c.getTitle() + " (" + c.getSchedule() + ").");
            }
        }
        store.save();
    }

    /** Marks a class as done: it frees its room and takes no more bookings. */
    public void complete(GymClass c) {
        if (c == null) throw new IllegalArgumentException("Select a class.");
        c.complete();
        store.save();
    }

    private static void checkChosen(Trainer trainer, Room room) {
        if (trainer == null) throw new IllegalArgumentException("Choose a trainer.");
        if (room == null) throw new IllegalArgumentException("Choose a room.");
    }

    /** The class must fit the room, and the room and trainer must be free then. skip = the class being edited. */
    private void checkFits(Room room, int capacity, Schedule slot, Trainer trainer, GymClass skip) {
        if (capacity > room.getCapacity())
            throw new IllegalArgumentException(room + " holds only " + room.getCapacity() + " people.");
        if (!room.checkAvailability(slot, skip))
            throw new IllegalArgumentException(room + " is already used at an overlapping time (" + slot + ").");
        for (GymClass other : store.getGymClasses()) {
            if (other == skip || other.getTrainer() != trainer || !other.isActive()) continue;
            for (Schedule s : other.getSchedules()) {
                if (s.overlaps(slot))
                    throw new IllegalArgumentException(trainer.getFullName() + " already leads " + other.getTitle() + " at " + s + ".");
            }
        }
    }

    private void notifyBooked(GymClass c, String message) {
        for (Booking b : c.getBookings()) {
            if (b.isActive()) notifications.send(b.getMember(), message);
        }
    }

    private static String trimOrEmpty(String s) { return s == null ? "" : s.trim(); }
}
