package gym.service;

import gym.data.DataStore;
import gym.model.GymClass;
import gym.model.Member;
import gym.model.Trainer;
import gym.model.enums.Role;
import gym.util.Validator;

import java.time.LocalDate;
import java.util.List;

/** Admin trainer management: add, update, remove, view assigned members. */
public class TrainerService {
    private final DataStore store = DataStore.getInstance();
    private final AccountService accounts = new AccountService();

    public Trainer add(String fullName, String phone, String email, String gender, String dateOfBirth,
                       String salary, String shiftHours, String specialization, String certification,
                       String experienceYears, String username, String password) {
        String name = Validator.required(fullName, "Full name");
        String ph = Validator.phone(phone);
        String em = Validator.email(email);
        LocalDate dob = Validator.pastDate(dateOfBirth, "Date of birth");
        double sal = Validator.nonNegativeDouble(salary, "Salary");
        int shift = Validator.positiveInt(shiftHours, "Shift hours");
        String spec = Validator.required(specialization, "Specialization");
        int exp = Validator.nonNegativeInt(experienceYears, "Experience years");
        checkNoDuplicate(ph, em, null);
        accounts.checkUsernameFree(username);
        AccountService.checkPassword(password);

        Trainer t = new Trainer(store.nextId(), name, ph, em, gender, dob, LocalDate.now(),
                sal, shift, spec, certification == null ? "" : certification.trim(), exp);
        store.getTrainers().add(t);
        accounts.createAccount(username, password, Role.TRAINER, t);
        store.save();
        return t;
    }

    public void update(Trainer t, String fullName, String phone, String email, String gender, String dateOfBirth,
                       String salary, String shiftHours, String specialization, String certification,
                       String experienceYears) {
        String name = Validator.required(fullName, "Full name");
        String ph = Validator.phone(phone);
        String em = Validator.email(email);
        LocalDate dob = Validator.pastDate(dateOfBirth, "Date of birth");
        double sal = Validator.nonNegativeDouble(salary, "Salary");
        int shift = Validator.positiveInt(shiftHours, "Shift hours");
        String spec = Validator.required(specialization, "Specialization");
        int exp = Validator.nonNegativeInt(experienceYears, "Experience years");
        checkNoDuplicate(ph, em, t);

        t.updateProfile(name, ph, em, gender, dob);
        t.setSalary(sal);
        t.setShiftHours(shift);
        t.updateTrainerDetails(spec, certification == null ? "" : certification.trim(), exp);
        store.save();
    }

    /** Unassigns the trainer's members and removes the login. Existing workout plans stay visible to members. */
    public void remove(Trainer t) {
        for (GymClass c : store.getGymClasses()) {
            if (c.getTrainer() == t && c.isActive()) {
                throw new IllegalStateException(t.getFullName() + " still leads " + c.getTitle()
                        + ". Cancel the class or give it to another trainer first.");
            }
        }
        for (Member m : store.getMembers()) {
            if (m.getTrainer() == t) m.assignTrainer(null); // includes inactive members
        }
        accounts.removeAccountOf(t);
        store.getTrainers().remove(t);
        store.save();
    }

    public List<Trainer> getAll() { return store.getTrainers(); }

    /** Active members assigned to this trainer. */
    public List<Member> getAssignedMembers(Trainer t) {
        return store.getMembers().stream()
                .filter(m -> m.getTrainer() == t && m.isActive())
                .toList();
    }

    private void checkNoDuplicate(String phone, String email, Trainer self) {
        for (Trainer other : store.getTrainers()) {
            if (other == self) continue;
            if (other.getPhone().equals(phone)) throw new IllegalArgumentException("A trainer with this phone already exists.");
            if (other.getEmail().equalsIgnoreCase(email)) throw new IllegalArgumentException("A trainer with this email already exists.");
        }
    }
}
