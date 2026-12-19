package gym.ui.admin;

import gym.model.Trainer;
import gym.service.TrainerService;
import gym.ui.Forms;
import gym.ui.PersonFields;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Admin screen: add, update and remove trainers. */
public class TrainersPanel extends JPanel {
    private final TrainerService trainerService = new TrainerService();
    private final DefaultTableModel model = Forms.readOnlyModel(
            "ID", "Name", "Phone", "Email", "Specialization", "Experience (yrs)", "Assigned members");
    private final JTable table = new JTable(model);
    private List<Trainer> shown = new ArrayList<>();

    public TrainersPanel() {
        super(new BorderLayout(5, 5));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Add Trainer");
        JButton edit = new JButton("Edit");
        JButton remove = new JButton("Remove");
        JButton refresh = new JButton("Refresh");
        buttons.add(add);
        buttons.add(edit);
        buttons.add(remove);
        buttons.add(refresh);
        add.addActionListener(e -> addTrainer());
        edit.addActionListener(e -> editTrainer());
        remove.addActionListener(e -> removeTrainer());
        refresh.addActionListener(e -> refresh());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        shown = new ArrayList<>(trainerService.getAll());
        model.setRowCount(0);
        for (Trainer t : shown) {
            model.addRow(new Object[]{t.getStaffId(), t.getFullName(), t.getPhone(), t.getEmail(),
                    t.getSpecialization(), t.getExperienceYears(), trainerService.getAssignedMembers(t).size()});
        }
    }

    private Trainer selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Forms.error(this, "Select a trainer first.");
            return null;
        }
        return shown.get(table.convertRowIndexToModel(row));
    }

    /** Fields of the trainer form. */
    private static class TrainerForm {
        final PersonFields pf = new PersonFields();
        final JTextField salary = new JTextField(20);
        final JTextField shiftHours = new JTextField(20);
        final JTextField specialization = new JTextField(20);
        final JTextField certification = new JTextField(20);
        final JTextField experience = new JTextField(20);

        JPanel build(Object... extra) {
            List<Object> rows = new ArrayList<>(List.of(pf.rows()));
            rows.addAll(List.of("Salary:", salary, "Shift hours:", shiftHours,
                    "Specialization:", specialization, "Certification:", certification,
                    "Experience (years):", experience));
            rows.addAll(List.of(extra));
            return Forms.grid(rows.toArray());
        }
    }

    private void addTrainer() {
        TrainerForm f = new TrainerForm();
        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        JPanel form = f.build("Username:", username, "Password (min 6):", password);

        if (Forms.showForm(this, "Add Trainer", form, () ->
                trainerService.add(f.pf.fullName.getText(), f.pf.phone.getText(), f.pf.email.getText(),
                        f.pf.genderValue(), f.pf.dateOfBirth.getText(), f.salary.getText(), f.shiftHours.getText(),
                        f.specialization.getText(), f.certification.getText(), f.experience.getText(),
                        username.getText(), new String(password.getPassword())))) {
            refresh();
        }
    }

    private void editTrainer() {
        Trainer t = selected();
        if (t == null) return;
        TrainerForm f = new TrainerForm();
        f.pf.fill(t);
        f.salary.setText(String.valueOf(t.getSalary()));
        f.shiftHours.setText(String.valueOf(t.getShiftHours()));
        f.specialization.setText(t.getSpecialization());
        f.certification.setText(t.getCertification());
        f.experience.setText(String.valueOf(t.getExperienceYears()));

        if (Forms.showForm(this, "Edit Trainer #" + t.getStaffId(), f.build(), () ->
                trainerService.update(t, f.pf.fullName.getText(), f.pf.phone.getText(), f.pf.email.getText(),
                        f.pf.genderValue(), f.pf.dateOfBirth.getText(), f.salary.getText(), f.shiftHours.getText(),
                        f.specialization.getText(), f.certification.getText(), f.experience.getText()))) {
            refresh();
        }
    }

    private void removeTrainer() {
        Trainer t = selected();
        if (t == null) return;
        int count = trainerService.getAssignedMembers(t).size();
        String msg = "Remove " + t.getFullName() + "?" + (count > 0 ? "\n" + count + " member(s) will be unassigned." : "");
        if (Forms.confirm(this, msg)) {
            Forms.run(this, () -> trainerService.remove(t));
            refresh();
        }
    }
}
