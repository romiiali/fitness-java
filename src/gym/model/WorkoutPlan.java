package gym.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Workout plan made by a trainer for one member. Owns its exercises (composition). */
public class WorkoutPlan implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int planId;
    private final Trainer trainer;
    private final Member member;
    private String title;
    private LocalDate startDate;
    private LocalDate endDate;
    private String notes;
    private final List<Exercise> exercises = new ArrayList<>();

    public WorkoutPlan(int planId, Trainer trainer, Member member,
                       String title, LocalDate startDate, LocalDate endDate, String notes) {
        this.planId = planId;
        this.trainer = trainer;
        this.member = member;
        update(title, startDate, endDate, notes);
        member.addWorkoutPlan(this);
    }

    public void update(String title, LocalDate startDate, LocalDate endDate, String notes) {
        this.title = title;
        this.startDate = startDate;
        this.endDate = endDate;
        this.notes = notes;
    }

    public void addExercise(Exercise e) { exercises.add(e); }
    public void removeExercise(Exercise e) { exercises.remove(e); }
    public void clearExercises() { exercises.clear(); }

    /** Detaches the plan from its member before it is deleted. */
    public void detach() { member.removeWorkoutPlan(this); }

    public int getPlanId() { return planId; }
    public Trainer getTrainer() { return trainer; }
    public Member getMember() { return member; }
    public String getTitle() { return title; }
    public LocalDate getStartDate() { return startDate; }
    public LocalDate getEndDate() { return endDate; }
    public String getNotes() { return notes; }
    public List<Exercise> getExercises() { return Collections.unmodifiableList(exercises); }

    @Override
    public String toString() { return title; }
}
