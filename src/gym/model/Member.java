package gym.model;

import gym.model.enums.MemberStatus;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Member extends Person {
    private static final long serialVersionUID = 1L;
    private final int memberId;
    private final LocalDate joinDate;
    private String emergencyContact;
    private String fitnessGoal;
    private MemberStatus status = MemberStatus.ACTIVE;
    private Trainer trainer;
    private final List<WorkoutPlan> workoutPlans = new ArrayList<>();
    private final List<Notification> notifications = new ArrayList<>();

    public Member(int memberId, String fullName, String phone, String email, String gender,
                  LocalDate dateOfBirth, String emergencyContact, String fitnessGoal) {
        super(fullName, phone, email, gender, dateOfBirth);
        this.memberId = memberId;
        this.joinDate = LocalDate.now();
        this.emergencyContact = emergencyContact;
        this.fitnessGoal = fitnessGoal;
    }

    public void updateMemberDetails(String emergencyContact, String fitnessGoal) {
        this.emergencyContact = emergencyContact;
        this.fitnessGoal = fitnessGoal;
    }

    public void deactivate() { status = MemberStatus.INACTIVE; }
    public void activate() { status = MemberStatus.ACTIVE; }
    public boolean isActive() { return status == MemberStatus.ACTIVE; }

    public void assignTrainer(Trainer trainer) { this.trainer = trainer; }
    void addWorkoutPlan(WorkoutPlan plan) { workoutPlans.add(plan); }
    void removeWorkoutPlan(WorkoutPlan plan) { workoutPlans.remove(plan); }
    public void addNotification(Notification n) { notifications.add(n); }

    @Override
    public String[] getDashboardTabs() {
        return new String[]{"My Profile", "Book Classes", "My Workout Plans", "My Payments", "Notifications"};
    }

    public int getMemberId() { return memberId; }
    public LocalDate getJoinDate() { return joinDate; }
    public String getEmergencyContact() { return emergencyContact; }
    public String getFitnessGoal() { return fitnessGoal; }
    public MemberStatus getStatus() { return status; }
    public Trainer getTrainer() { return trainer; }
    public List<WorkoutPlan> viewWorkoutPlans() { return Collections.unmodifiableList(workoutPlans); }
    public List<Notification> getNotifications() { return Collections.unmodifiableList(notifications); }
}
