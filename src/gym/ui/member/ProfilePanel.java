package gym.ui.member;

import gym.model.Member;
import gym.service.MemberService;
import gym.ui.Forms;
import gym.ui.PersonFields;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Member screen: view and edit own profile. */
public class ProfilePanel extends JPanel {
    private final MemberService memberService = new MemberService();
    private final Member member;
    private final PersonFields pf = new PersonFields();
    private final JTextField emergency = new JTextField(20);
    private final JTextField goal = new JTextField(20);
    private final JLabel info = new JLabel();

    public ProfilePanel(Member member) {
        super(new BorderLayout(5, 5));
        this.member = member;

        List<Object> rows = new ArrayList<>(List.of(pf.rows()));
        rows.addAll(List.of("Emergency contact:", emergency, "Fitness goal:", goal));
        JPanel form = Forms.grid(rows.toArray());

        JButton save = new JButton("Save Changes");
        JButton reset = new JButton("Undo Changes");
        save.addActionListener(e -> save());
        reset.addActionListener(e -> load());
        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttons.add(save);
        buttons.add(reset);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.add(form, BorderLayout.NORTH);
        add(info, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        load();
    }

    private void load() {
        pf.fill(member);
        emergency.setText(Forms.text(member.getEmergencyContact()));
        goal.setText(Forms.text(member.getFitnessGoal()));
        info.setText("Member #" + member.getMemberId() + "   Joined: " + member.getJoinDate()
                + "   Status: " + member.getStatus()
                + "   Trainer: " + (member.getTrainer() == null ? "none" : member.getTrainer().getFullName()));
    }

    private void save() {
        Forms.run(this, () -> {
            memberService.update(member, pf.fullName.getText(), pf.phone.getText(), pf.email.getText(),
                    pf.genderValue(), pf.dateOfBirth.getText(), emergency.getText(), goal.getText());
            Forms.info(this, "Profile saved.");
        });
    }
}
