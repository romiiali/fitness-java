package gym.ui.trainer;

import gym.model.Trainer;
import gym.ui.admin.ClassesPanel;

/** Trainer screen: the same class schedule as the admin's, showing and creating only this trainer's classes. */
public class MyClassesPanel extends ClassesPanel {
    public MyClassesPanel(Trainer trainer) { super(trainer); }
}
