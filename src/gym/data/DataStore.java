package gym.data;

import gym.model.Attendance;
import gym.model.Equipment;
import gym.model.GymClass;
import gym.model.Member;
import gym.model.Room;
import gym.model.Trainer;
import gym.model.User;
import gym.model.WorkoutPlan;

import gym.model.Invoice;
import gym.model.MembershipPlan;
import gym.model.Payment;
import gym.model.Subscription;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Holds all system data in memory and saves it to data/gym.dat.
 * Singleton: the whole program shares one DataStore object (getInstance()).
 */
public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    // -Dgym.data=<file> runs on another file (O's ClassesPreview uses it); normally data/gym.dat
    private static final File FILE = new File(System.getProperty("gym.data", "data/gym.dat"));
    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Trainer> trainers = new ArrayList<>();
    private final List<WorkoutPlan> workoutPlans = new ArrayList<>();
    // The lists below are not final and created on first use, so a gym.dat saved before these lists existed still loads.
    private List<GymClass> gymClasses;
    private List<Room> rooms;
    private List<Attendance> attendances;
    private List<Equipment> equipment;
    private List<MembershipPlan> membershipPlans;
    private List<Subscription> subscriptions;
    private List<Invoice> invoices;
    private List<Payment> payments;
    private int lastId = 0;

    private DataStore() { }



    public static synchronized DataStore getInstance() {
        if (instance == null) instance = load();
        return instance;
    }

    private static DataStore load() {
        if (!FILE.exists()) return new DataStore();
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(FILE))) {
            return (DataStore) in.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new IllegalStateException("Could not read " + FILE + ": " + e.getMessage(), e);
        }
    }

    public synchronized void save() {
        File parent = FILE.getParentFile();
        if (parent != null) parent.mkdirs();
        File tmp = new File(FILE.getPath() + ".tmp");
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(tmp))) {
            out.writeObject(this);
        } catch (IOException e) {
            throw new IllegalStateException("Could not save data: " + e.getMessage(), e);
        }
        // write to a temp file first so a crash never leaves a half-written gym.dat
        if (FILE.exists() && !FILE.delete() || !tmp.renameTo(FILE)) {
            throw new IllegalStateException("Could not replace " + FILE);
        }
    }

    public synchronized int nextId() { return ++lastId; }

    // created on first use (see the fields above)
    public List<GymClass> getGymClasses() {
        if (gymClasses == null) gymClasses = new ArrayList<>();
        return gymClasses;
    }

    public List<Room> getRooms() {
        if (rooms == null) rooms = new ArrayList<>();
        return rooms;
    }

    public List<Attendance> getAttendances() {
        if (attendances == null) attendances = new ArrayList<>();
        return attendances;
    }

    public List<Equipment> getEquipment() {
        if (equipment == null) equipment = new ArrayList<>();
        return equipment;
    }

    public List<User> getUsers() { return users; }
    public List<Member> getMembers() { return members; }
    public List<Trainer> getTrainers() { return trainers; }
    public List<WorkoutPlan> getWorkoutPlans() { return workoutPlans; }

    public List<MembershipPlan> getMembershipPlans() {
        if (membershipPlans == null) membershipPlans = new ArrayList<>();
        return membershipPlans;
    }

    public List<Subscription> getSubscriptions() {
        if (subscriptions == null) subscriptions = new ArrayList<>();
        return subscriptions;
    }

    public List<Invoice> getInvoices() {
        if (invoices == null) invoices = new ArrayList<>();
        return invoices;
    }

    public List<Payment> getPayments() {
        if (payments == null) payments = new ArrayList<>();
        return payments;
    }

}
