package gym.ui.trainer;

import gym.model.Exercise;
import gym.model.Member;
import gym.model.Trainer;
import gym.model.WorkoutPlan;
import gym.service.TrainerService;
import gym.service.WorkoutPlanService;
import gym.ui.Forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Trainer screen: create, edit and delete workout plans for assigned members (UC-05). */
public class WorkoutPlansPanel extends JPanel {
    private final WorkoutPlanService planService = new WorkoutPlanService();
    private final TrainerService trainerService = new TrainerService();
    private final Trainer trainer;
    private final DefaultTableModel model =
            Forms.readOnlyModel("ID", "Title", "Member", "Start", "End", "Exercises");
    private final JTable table = new JTable(model);
    private List<WorkoutPlan> shown = new ArrayList<>();

    public WorkoutPlansPanel(Trainer trainer) {
        super(new BorderLayout(5, 5));
        this.trainer = trainer;
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton create = new JButton("Create Plan");
        JButton edit = new JButton("Edit");
        JButton delete = new JButton("Delete");
        JButton refresh = new JButton("Refresh");
        buttons.add(create);
        buttons.add(edit);
        buttons.add(delete);
        buttons.add(refresh);
        create.addActionListener(e -> openEditor(null));
        edit.addActionListener(e -> {
            WorkoutPlan p = selected();
            if (p != null) openEditor(p);
        });
        delete.addActionListener(e -> deletePlan());
        refresh.addActionListener(e -> refresh());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        shown = planService.getPlansByTrainer(trainer);
        model.setRowCount(0);
        for (WorkoutPlan p : shown) {
            model.addRow(new Object[]{p.getPlanId(), p.getTitle(), p.getMember().getFullName(),
                    p.getStartDate(), p.getEndDate(), p.getExercises().size()});
        }
    }

    private WorkoutPlan selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Forms.error(this, "Select a plan first.");
            return null;
        }
        return shown.get(table.convertRowIndexToModel(row));
    }

    private void deletePlan() {
        WorkoutPlan p = selected();
        if (p == null) return;
        if (Forms.confirm(this, "Delete plan '" + p.getTitle() + "'?")) {
            Forms.run(this, () -> planService.delete(trainer, p));
            refresh();
        }
    }

    /** plan == null creates a new plan; otherwise edits it. */
    private void openEditor(WorkoutPlan plan) {
        JComboBox<Member> memberBox = new JComboBox<>();
        if (plan == null) {
            List<Member> members = trainerService.getAssignedMembers(trainer);
            if (members.isEmpty()) {
                Forms.error(this, "You have no assigned members yet. Ask the admin to assign one.");
                return;
            }
            members.forEach(memberBox::addItem);
        } else {
            memberBox.addItem(plan.getMember());
            memberBox.setEnabled(false); // a plan stays with its member
        }

        JTextField title = new JTextField(plan == null ? "" : plan.getTitle(), 20);
        JTextField start = new JTextField(plan == null ? LocalDate.now().toString() : plan.getStartDate().toString(), 20);
        JTextField end = new JTextField(plan == null ? LocalDate.now().plusWeeks(4).toString() : plan.getEndDate().toString(), 20);
        JTextArea notes = new JTextArea(plan == null ? "" : plan.getNotes(), 3, 20);

        List<Exercise> exercises = new ArrayList<>(plan == null ? List.of() : plan.getExercises());
        DefaultTableModel exModel = Forms.readOnlyModel("Exercise", "Muscle", "Sets", "Reps", "Rest (s)");
        Runnable fillExercises = () -> {
            exModel.setRowCount(0);
            for (Exercise e : exercises) {
                exModel.addRow(new Object[]{e.getName(), e.getTargetMuscle(), e.getSets(), e.getReps(), e.getRestSeconds()});
            }
        };
        fillExercises.run();
        JTable exTable = new JTable(exModel);
        JScrollPane exScroll = new JScrollPane(exTable);
        exScroll.setPreferredSize(new Dimension(450, 140));

        JButton addEx = new JButton("Add Exercise");
        JButton removeEx = new JButton("Remove Selected");
        addEx.addActionListener(e -> {
            Exercise ex = askExercise(addEx);
            if (ex != null) {
                exercises.add(ex);
                fillExercises.run();
            }
        });
        removeEx.addActionListener(e -> {
            int row = exTable.getSelectedRow();
            if (row >= 0) {
                exercises.remove(row);
                fillExercises.run();
            }
        });
        JPanel exButtons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        exButtons.add(addEx);
        exButtons.add(removeEx);

        JPanel exPanel = new JPanel(new BorderLayout());
        exPanel.add(exScroll, BorderLayout.CENTER);
        exPanel.add(exButtons, BorderLayout.SOUTH);

        JPanel form = new JPanel(new BorderLayout(5, 5));
        form.add(Forms.grid("Member:", memberBox, "Title:", title, "Start date (yyyy-MM-dd):", start,
                "End date (yyyy-MM-dd):", end, "Notes:", new JScrollPane(notes)), BorderLayout.NORTH);
        form.add(exPanel, BorderLayout.CENTER);

        String dialogTitle = plan == null ? "Create Workout Plan" : "Edit Workout Plan";
        if (Forms.showForm(this, dialogTitle, form, () -> {
            if (plan == null) {
                planService.create(trainer, (Member) memberBox.getSelectedItem(), title.getText(),
                        start.getText(), end.getText(), notes.getText(), exercises);
            } else {
                planService.update(trainer, plan, title.getText(), start.getText(), end.getText(),
                        notes.getText(), exercises);
            }
        })) {
            refresh();
        }
    }

    private Exercise askExercise(Component parent) {
        JTextField name = new JTextField(15);
        JTextField muscle = new JTextField(15);
        JTextField sets = new JTextField("3", 15);
        JTextField reps = new JTextField("10", 15);
        JTextField rest = new JTextField("60", 15);
        Exercise[] result = new Exercise[1];
        Forms.showForm(parent, "Add Exercise",
                Forms.grid("Name:", name, "Target muscle:", muscle, "Sets:", sets, "Reps:", reps, "Rest (seconds):", rest),
                () -> result[0] = planService.buildExercise(name.getText(), muscle.getText(),
                        sets.getText(), reps.getText(), rest.getText()));
        return result[0];
    }
}
