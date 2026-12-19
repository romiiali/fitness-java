package gym.model;

import java.io.Serializable;

/** Part of a WorkoutPlan (composition): only exists inside its plan. */
public class Exercise implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String name;
    private final String targetMuscle;
    private final int sets;
    private final int reps;
    private final int restSeconds;

    public Exercise(String name, String targetMuscle, int sets, int reps, int restSeconds) {
        this.name = name;
        this.targetMuscle = targetMuscle;
        this.sets = sets;
        this.reps = reps;
        this.restSeconds = restSeconds;
    }

    public String getDetails() {
        return name + " (" + targetMuscle + "): " + sets + " x " + reps + ", rest " + restSeconds + "s";
    }

    public String getName() { return name; }
    public String getTargetMuscle() { return targetMuscle; }
    public int getSets() { return sets; }
    public int getReps() { return reps; }
    public int getRestSeconds() { return restSeconds; }
}
