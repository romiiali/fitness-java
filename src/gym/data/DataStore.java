package gym.data;

import gym.model.Member;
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
 * Owned by M (core); minimal version with the lists R's features need.
 */
public class DataStore implements Serializable {
    private static final long serialVersionUID = 1L;
    private static final File FILE = new File("data/gym.dat");
    private static DataStore instance;

    private final List<User> users = new ArrayList<>();
    private final List<Member> members = new ArrayList<>();
    private final List<Trainer> trainers = new ArrayList<>();
    private final List<WorkoutPlan> workoutPlans = new ArrayList<>();
    private int lastId = 0;

    private DataStore() { }

    private final List<MembershipPlan> membershipPlans = new ArrayList<>();
    private final List<Subscription> subscriptions = new ArrayList<>();
    private final List<Invoice> invoices = new ArrayList<>();
    private final List<Payment> payments = new ArrayList<>();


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

    public List<User> getUsers() { return users; }
    public List<Member> getMembers() { return members; }
    public List<Trainer> getTrainers() { return trainers; }
    public List<WorkoutPlan> getWorkoutPlans() { return workoutPlans; }
    
    public List<MembershipPlan> getMembershipPlans() {
        return membershipPlans;
    }

    public List<Subscription> getSubscriptions() {
        return subscriptions;
    }

    public List<Invoice> getInvoices() {
        return invoices;
    }

    public List<Payment> getPayments() {
        return payments;
    }

}
