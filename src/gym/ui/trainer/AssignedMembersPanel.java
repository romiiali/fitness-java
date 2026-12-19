package gym.ui.trainer;

import gym.model.Member;
import gym.model.Trainer;
import gym.service.TrainerService;
import gym.ui.Forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Trainer screen: members assigned to the logged-in trainer. */
public class AssignedMembersPanel extends JPanel {
    private final TrainerService trainerService = new TrainerService();
    private final Trainer trainer;
    private final DefaultTableModel model =
            Forms.readOnlyModel("ID", "Name", "Phone", "Fitness goal", "Workout plans");

    public AssignedMembersPanel(Trainer trainer) {
        super(new BorderLayout(5, 5));
        this.trainer = trainer;
        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(refresh);
        add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        for (Member m : trainerService.getAssignedMembers(trainer)) {
            model.addRow(new Object[]{m.getMemberId(), m.getFullName(), m.getPhone(),
                    Forms.text(m.getFitnessGoal()), m.viewWorkoutPlans().size()});
        }
    }
}
