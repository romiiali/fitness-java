package gym.service;

import gym.data.DataStore;
import gym.model.Member;
import gym.model.Trainer;
import gym.model.enums.Role;
import gym.util.Validator;

import java.time.LocalDate;
import java.util.List;

/** Member management: register, search, update, deactivate, assign trainer (UC-01). */
public class MemberService {
    private final DataStore store = DataStore.getInstance();
    private final AccountService accounts = new AccountService();
    private final NotificationService notifications = new NotificationService();

    /** UC-01 Register Member: validates data, checks duplicates, generates an ID and creates the login account. */
    public Member register(String fullName, String phone, String email, String gender, String dateOfBirth,
                           String emergencyContact, String fitnessGoal, String username, String password) {
        String name = Validator.required(fullName, "Full name");
        String ph = Validator.phone(phone);
        String em = Validator.email(email);
        LocalDate dob = Validator.pastDate(dateOfBirth, "Date of birth");
        checkNoDuplicate(ph, em, null);
        accounts.checkUsernameFree(username);
        AccountService.checkPassword(password);

        Member m = new Member(store.nextId(), name, ph, em, gender, dob,
                emptyToNull(emergencyContact), emptyToNull(fitnessGoal));
        store.getMembers().add(m);
        accounts.createAccount(username, password, Role.MEMBER, m);
        store.save();
        return m;
    }

    /** Used by the admin (all fields) and by a member editing their own profile. */
    public void update(Member m, String fullName, String phone, String email, String gender, String dateOfBirth,
                       String emergencyContact, String fitnessGoal) {
        String name = Validator.required(fullName, "Full name");
        String ph = Validator.phone(phone);
        String em = Validator.email(email);
        LocalDate dob = Validator.pastDate(dateOfBirth, "Date of birth");
        checkNoDuplicate(ph, em, m);
        m.updateProfile(name, ph, em, gender, dob);
        m.updateMemberDetails(emptyToNull(emergencyContact), emptyToNull(fitnessGoal));
        store.save();
    }

    /** Matches name, phone, email or member ID. An empty query returns everyone. */
    public List<Member> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase();
        return store.getMembers().stream()
                .filter(m -> q.isEmpty()
                        || m.getFullName().toLowerCase().contains(q)
                        || m.getPhone().contains(q)
                        || m.getEmail().toLowerCase().contains(q)
                        || String.valueOf(m.getMemberId()).equals(q))
                .toList();
    }

    /** Deactivation keeps the record (history, payments) and only changes the status. */
    public void deactivate(Member m) {
        m.deactivate();
        store.save();
    }

    public void reactivate(Member m) {
        m.activate();
        store.save();
    }

    /** Pass null to remove the trainer. */
    public void assignTrainer(Member m, Trainer t) {
        if (t != null && !m.isActive()) throw new IllegalArgumentException("Cannot assign a trainer to an inactive member.");
        m.assignTrainer(t);
        if (t != null) notifications.send(m, "Your trainer is now " + t.getFullName() + ".");
        store.save();
    }

    private void checkNoDuplicate(String phone, String email, Member self) {
        for (Member other : store.getMembers()) {
            if (other == self) continue;
            if (other.getPhone().equals(phone)) throw new IllegalArgumentException("A member with this phone already exists.");
            if (other.getEmail().equalsIgnoreCase(email)) throw new IllegalArgumentException("A member with this email already exists.");
        }
    }

    private static String emptyToNull(String s) { return s == null || s.isBlank() ? null : s.trim(); }
}
