package gym.ui;

import gym.model.Member;
import gym.model.Person;
import gym.model.Trainer;
import gym.model.User;
import gym.ui.admin.AdminPaymentsPanel;
import gym.ui.admin.CheckInPanel;
import gym.ui.admin.ClassesPanel;
import gym.ui.admin.EquipmentPanel;
import gym.ui.admin.MembersPanel;
import gym.ui.admin.PlanManagementPanel;
import gym.ui.admin.TrainersPanel;
import gym.ui.member.ClassBookingPanel;
import gym.ui.member.MemberPaymentsPanel;
import gym.ui.member.MyWorkoutPlansPanel;
import gym.ui.member.NotificationsPanel;
import gym.ui.member.ProfilePanel;
import gym.ui.trainer.AssignedMembersPanel;
import gym.ui.trainer.MyClassesPanel;
import gym.ui.trainer.WorkoutPlansPanel;

import javax.swing.*;
import java.awt.*;

/** The main window after login. The tabs depend on who logged in. */
public class MainFrame extends JFrame {
    private final Person person;
    private final JTabbedPane tabs = new JTabbedPane();

    public MainFrame(User user) {
        this.person = user.getPerson();
        setTitle("Gym Management System");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel welcome = new JLabel("Welcome, " + person.getFullName() + " (" + user.getRole() + ")");
        JButton logoutButton = new JButton("Logout");
        logoutButton.addActionListener(e -> logout());

        JPanel top = new JPanel(new BorderLayout());
        top.setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        top.add(welcome, BorderLayout.WEST);
        top.add(logoutButton, BorderLayout.EAST);

        // polymorphism: Admin, Trainer and Member each return their own tabs
        for (String tabName : person.getDashboardTabs()) {
            tabs.addTab(tabName, new JPanel());
        }
        tabs.addChangeListener(e -> openSelectedTab());
        openSelectedTab();

        add(top, BorderLayout.NORTH);
        add(tabs, BorderLayout.CENTER);
        setSize(1050, 650);
        setLocationRelativeTo(null);
    }

    /** Builds the screen again each time its tab is opened, so it always shows the newest data. */
    private void openSelectedTab() {
        int index = tabs.getSelectedIndex();
        String tabName = tabs.getTitleAt(index);
        tabs.setComponentAt(index, createPanel(tabName));
    }

    private JPanel createPanel(String tabName) {
        if (person instanceof Member) {
            return createMemberPanel(tabName, (Member) person);
        }
        if (person instanceof Trainer) {
            return createTrainerPanel(tabName, (Trainer) person);
        }
        return createAdminPanel(tabName);
    }

    private JPanel createAdminPanel(String tabName) {
        switch (tabName) {
            case "Members": return new MembersPanel();
            case "Trainers": return new TrainersPanel();
            case "Plans": return new PlanManagementPanel();
            case "Payments": return new AdminPaymentsPanel();
            case "Classes": return new ClassesPanel();
            case "Check-In": return new CheckInPanel();
            case "Equipment": return new EquipmentPanel();
            default: throw new IllegalArgumentException("Unknown tab: " + tabName);
        }
    }

    private JPanel createTrainerPanel(String tabName, Trainer trainer) {
        switch (tabName) {
            case "My Members": return new AssignedMembersPanel(trainer);
            case "Workout Plans": return new WorkoutPlansPanel(trainer);
            case "My Classes": return new MyClassesPanel(trainer);
            default: throw new IllegalArgumentException("Unknown tab: " + tabName);
        }
    }

    private JPanel createMemberPanel(String tabName, Member member) {
        switch (tabName) {
            case "My Profile": return new ProfilePanel(member);
            case "Book Classes": return new ClassBookingPanel(member);
            case "My Workout Plans": return new MyWorkoutPlansPanel(member);
            case "My Payments": return new MemberPaymentsPanel(member);
            case "Notifications": return new NotificationsPanel(member);
            default: throw new IllegalArgumentException("Unknown tab: " + tabName);
        }
    }

    private void logout() {
        new LoginFrame().setVisible(true);
        dispose();
    }
}
