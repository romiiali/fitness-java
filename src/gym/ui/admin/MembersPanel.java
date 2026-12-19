package gym.ui.admin;

import gym.model.Member;
import gym.model.Trainer;
import gym.service.MemberService;
import gym.service.TrainerService;
import gym.ui.Forms;
import gym.ui.PersonFields;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Admin screen: register, search, edit, deactivate members and assign trainers. */
public class MembersPanel extends JPanel {
    private final MemberService memberService = new MemberService();
    private final TrainerService trainerService = new TrainerService();
    private final DefaultTableModel model =
            Forms.readOnlyModel("ID", "Name", "Phone", "Email", "Status", "Trainer", "Joined");
    private final JTable table = new JTable(model);
    private final JTextField searchField = new JTextField(20);
    private List<Member> shown = new ArrayList<>();

    public MembersPanel() {
        super(new BorderLayout(5, 5));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton search = new JButton("Search");
        top.add(new JLabel("Search (name, phone, email, ID):"));
        top.add(searchField);
        top.add(search);
        search.addActionListener(e -> refresh());
        searchField.addActionListener(e -> refresh());

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton add = new JButton("Register Member");
        JButton edit = new JButton("Edit");
        JButton toggle = new JButton("Deactivate / Reactivate");
        JButton assign = new JButton("Assign Trainer");
        buttons.add(add);
        buttons.add(edit);
        buttons.add(toggle);
        buttons.add(assign);
        add.addActionListener(e -> register());
        edit.addActionListener(e -> edit());
        toggle.addActionListener(e -> toggleStatus());
        assign.addActionListener(e -> assignTrainer());

        add(top, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        shown = memberService.search(searchField.getText());
        model.setRowCount(0);
        for (Member m : shown) {
            model.addRow(new Object[]{m.getMemberId(), m.getFullName(), m.getPhone(), m.getEmail(),
                    m.getStatus(), Forms.text(m.getTrainer()), m.getJoinDate()});
        }
    }

    private Member selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Forms.error(this, "Select a member first.");
            return null;
        }
        return shown.get(table.convertRowIndexToModel(row));
    }

    private void register() {
        PersonFields pf = new PersonFields();
        JTextField emergency = new JTextField(20);
        JTextField goal = new JTextField(20);
        JTextField username = new JTextField(20);
        JPasswordField password = new JPasswordField(20);
        JPanel form = grid(pf, emergency, goal, "Username:", username, "Password (min 6):", password);

        boolean ok = Forms.showForm(this, "Register Member", form, () ->
                memberService.register(pf.fullName.getText(), pf.phone.getText(), pf.email.getText(),
                        pf.genderValue(), pf.dateOfBirth.getText(), emergency.getText(), goal.getText(),
                        username.getText(), new String(password.getPassword())));
        if (ok) {
            refresh();
            Forms.info(this, "Member registered.");
        }
    }

    private void edit() {
        Member m = selected();
        if (m == null) return;
        PersonFields pf = new PersonFields();
        pf.fill(m);
        JTextField emergency = new JTextField(Forms.text(m.getEmergencyContact()), 20);
        JTextField goal = new JTextField(Forms.text(m.getFitnessGoal()), 20);
        JPanel form = grid(pf, emergency, goal);

        if (Forms.showForm(this, "Edit Member #" + m.getMemberId(), form, () ->
                memberService.update(m, pf.fullName.getText(), pf.phone.getText(), pf.email.getText(),
                        pf.genderValue(), pf.dateOfBirth.getText(), emergency.getText(), goal.getText()))) {
            refresh();
        }
    }

    private void toggleStatus() {
        Member m = selected();
        if (m == null) return;
        if (m.isActive()) {
            if (Forms.confirm(this, "Deactivate " + m.getFullName() + "?")) memberService.deactivate(m);
        } else {
            memberService.reactivate(m);
        }
        refresh();
    }

    private void assignTrainer() {
        Member m = selected();
        if (m == null) return;
        List<Trainer> trainers = trainerService.getAll();
        JComboBox<Object> combo = new JComboBox<>();
        combo.addItem("(no trainer)");
        trainers.forEach(combo::addItem);
        if (m.getTrainer() != null) combo.setSelectedItem(m.getTrainer());

        if (Forms.showForm(this, "Assign Trainer to " + m.getFullName(), Forms.grid("Trainer:", combo), () -> {
            Object choice = combo.getSelectedItem();
            memberService.assignTrainer(m, choice instanceof Trainer t ? t : null);
        })) {
            refresh();
        }
    }

    private static JPanel grid(PersonFields pf, JTextField emergency, JTextField goal, Object... extra) {
        List<Object> rows = new ArrayList<>(List.of(pf.rows()));
        rows.addAll(List.of("Emergency contact:", emergency, "Fitness goal:", goal));
        rows.addAll(List.of(extra));
        return Forms.grid(rows.toArray());
    }
}
