package gym.service;

import gym.data.DataStore;
import gym.model.Exercise;
import gym.model.Member;
import gym.model.Trainer;
import gym.model.WorkoutPlan;
import gym.util.Validator;

import java.time.LocalDate;
import java.util.List;

/** UC-05 Create Workout Plan, plus update/delete and viewing plans. */
public class WorkoutPlanService {
    private final DataStore store = DataStore.getInstance();
    private final NotificationService notifications = new NotificationService();

    /** Validates one exercise row typed in the UI. */
    public Exercise buildExercise(String name, String targetMuscle, String sets, String reps, String restSeconds) {
        return new Exercise(
                Validator.required(name, "Exercise name"),
                Validator.required(targetMuscle, "Target muscle"),
                Validator.positiveInt(sets, "Sets"),
                Validator.positiveInt(reps, "Reps"),
                Validator.nonNegativeInt(restSeconds, "Rest seconds"));
    }

    /** UC-05: the member must be assigned to this trainer; the plan needs at least one exercise. */
    public WorkoutPlan create(Trainer trainer, Member member, String title, String startDate, String endDate,
                              String notes, List<Exercise> exercises) {
        if (member == null) throw new IllegalArgumentException("Select a member.");
        if (member.getTrainer() != trainer || !member.isActive())
            throw new IllegalArgumentException("This member is not assigned to you.");
        String t = Validator.required(title, "Title");
        LocalDate[] dates = checkDates(startDate, endDate);
        checkExercises(exercises);

        WorkoutPlan plan = new WorkoutPlan(store.nextId(), trainer, member, t, dates[0], dates[1], trimOrEmpty(notes));
        exercises.forEach(plan::addExercise);
        store.getWorkoutPlans().add(plan);
        notifications.send(member, "New workout plan from " + trainer.getFullName() + ": " + t);
        store.save();
        return plan;
    }

    public void update(Trainer trainer, WorkoutPlan plan, String title, String startDate, String endDate,
                       String notes, List<Exercise> exercises) {
        checkOwner(trainer, plan);
        String t = Validator.required(title, "Title");
        LocalDate[] dates = checkDates(startDate, endDate);
        checkExercises(exercises);

        plan.update(t, dates[0], dates[1], trimOrEmpty(notes));
        plan.clearExercises();
        exercises.forEach(plan::addExercise);
        notifications.send(plan.getMember(), "Your workout plan '" + t + "' was updated.");
        store.save();
    }

    public void delete(Trainer trainer, WorkoutPlan plan) {
        checkOwner(trainer, plan);
        plan.detach();
        store.getWorkoutPlans().remove(plan);
        store.save();
    }

    public List<WorkoutPlan> getPlansByTrainer(Trainer trainer) {
        return store.getWorkoutPlans().stream().filter(p -> p.getTrainer() == trainer).toList();
    }

    public List<WorkoutPlan> getPlansForMember(Member member) {
        return member.viewWorkoutPlans();
    }

    private static void checkOwner(Trainer trainer, WorkoutPlan plan) {
        if (plan == null) throw new IllegalArgumentException("Select a plan.");
        if (plan.getTrainer() != trainer) throw new IllegalArgumentException("You can only change your own plans.");
    }

    private static LocalDate[] checkDates(String startDate, String endDate) {
        LocalDate start = Validator.date(startDate, "Start date");
        LocalDate end = Validator.date(endDate, "End date");
        if (end.isBefore(start)) throw new IllegalArgumentException("End date must be on or after the start date.");
        return new LocalDate[]{start, end};
    }

    private static void checkExercises(List<Exercise> exercises) {
        if (exercises == null || exercises.isEmpty()) throw new IllegalArgumentException("Add at least one exercise.");
    }

    private static String trimOrEmpty(String s) { return s == null ? "" : s.trim(); }
}
