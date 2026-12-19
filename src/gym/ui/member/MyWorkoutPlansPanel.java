package gym.ui.member;

import gym.model.Exercise;
import gym.model.Member;
import gym.model.WorkoutPlan;
import gym.service.WorkoutPlanService;
import gym.ui.Forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** Member screen: read-only view of own workout plans (UC-05 View Workout Plan). */
public class MyWorkoutPlansPanel extends JPanel {
    private final WorkoutPlanService planService = new WorkoutPlanService();
    private final Member member;
    private final JList<WorkoutPlan> planList = new JList<>();
    private final JLabel header = new JLabel(" ");
    private final DefaultTableModel exModel =
            Forms.readOnlyModel("Exercise", "Muscle", "Sets", "Reps", "Rest (s)");

    public MyWorkoutPlansPanel(Member member) {
        super(new BorderLayout(5, 5));
        this.member = member;
        planList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        planList.addListSelectionListener(e -> { if (!e.getValueIsAdjusting()) showPlan(planList.getSelectedValue()); });

        JScrollPane left = new JScrollPane(planList);
        left.setPreferredSize(new Dimension(200, 0));
        JPanel right = new JPanel(new BorderLayout(5, 5));
        right.add(header, BorderLayout.NORTH);
        right.add(new JScrollPane(new JTable(exModel)), BorderLayout.CENTER);

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(refresh);

        add(left, BorderLayout.WEST);
        add(right, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        List<WorkoutPlan> plans = planService.getPlansForMember(member);
        planList.setListData(plans.toArray(new WorkoutPlan[0]));
        if (plans.isEmpty()) {
            header.setText("You have no workout plans yet.");
            exModel.setRowCount(0);
        } else {
            planList.setSelectedIndex(0);
        }
    }

    private void showPlan(WorkoutPlan p) {
        exModel.setRowCount(0);
        if (p == null) return;
        header.setText("<html><b>" + escape(p.getTitle()) + "</b> by " + escape(p.getTrainer().getFullName())
                + " &nbsp; " + p.getStartDate() + " to " + p.getEndDate()
                + (p.getNotes().isEmpty() ? "" : "<br>Notes: " + escape(p.getNotes())) + "</html>");
        for (Exercise e : p.getExercises()) {
            exModel.addRow(new Object[]{e.getName(), e.getTargetMuscle(), e.getSets(), e.getReps(), e.getRestSeconds()});
        }
    }

    private static String escape(String s) {
        return s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;");
    }
}
