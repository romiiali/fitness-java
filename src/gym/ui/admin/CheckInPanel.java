package gym.ui.admin;

import gym.model.Attendance;
import gym.service.CheckInService;
import gym.service.EntryDeniedException;
import gym.ui.Forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Admin screen at the front desk: UC-03 Check In Member, check-out and the attendance history. */
public class CheckInPanel extends JPanel {
    private static final Color ALLOWED = new Color(0x2E7D32);
    private static final Color DENIED = new Color(0xC62828);
    private final CheckInService checkInService = new CheckInService();
    private final JTextField memberId = new JTextField(8);
    private final JLabel banner = new JLabel("Enter a member ID, then Check In or Check Out.");
    private final DefaultTableModel model =
            Forms.readOnlyModel("Member ID", "Member", "Date", "Check-in", "Check-out");

    public CheckInPanel() {
        super(new BorderLayout(5, 5));

        JButton checkIn = new JButton("Check In");
        JButton checkOut = new JButton("Check Out");
        checkIn.addActionListener(e -> checkIn());
        memberId.addActionListener(e -> checkIn()); // Enter in the field = Check In
        checkOut.addActionListener(e -> checkOut());
        JPanel form = new JPanel(new FlowLayout(FlowLayout.LEFT));
        form.add(new JLabel("Member ID:"));
        form.add(memberId);
        form.add(checkIn);
        form.add(checkOut);

        banner.setOpaque(true);
        banner.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JPanel top = new JPanel(new BorderLayout(5, 5));
        top.add(form, BorderLayout.NORTH);
        top.add(banner, BorderLayout.SOUTH);

        JButton refresh = new JButton("Refresh");
        refresh.addActionListener(e -> refresh());
        JPanel south = new JPanel(new FlowLayout(FlowLayout.LEFT));
        south.add(refresh);

        JPanel history = new JPanel(new BorderLayout());
        history.setBorder(BorderFactory.createTitledBorder("Attendance history"));
        history.add(new JScrollPane(new JTable(model)), BorderLayout.CENTER);

        add(top, BorderLayout.NORTH);
        add(history, BorderLayout.CENTER);
        add(south, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        model.setRowCount(0);
        for (Attendance a : checkInService.getHistory()) {
            model.addRow(new Object[]{a.getMember().getMemberId(), a.getMember().getFullName(), a.getDate(),
                    a.getCheckInTime(), a.getCheckOutTime() == null ? "(inside)" : a.getCheckOutTime()});
        }
    }

    private void checkIn() {
        try {
            Attendance a = checkInService.checkIn(memberId.getText());
            show(ALLOWED, "Welcome, " + a.getMember().getFullName() + "! Checked in at " + a.getCheckInTime() + ".");
            memberId.setText("");
            refresh();
        } catch (EntryDeniedException ex) { // UC-03 «extend» Deny Entry
            show(DENIED, "Entry denied: " + ex.getMessage());
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Deny Entry", JOptionPane.WARNING_MESSAGE);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            show(DENIED, ex.getMessage());
        }
    }

    private void checkOut() {
        try {
            Attendance a = checkInService.checkOut(memberId.getText());
            show(ALLOWED, "Goodbye, " + a.getMember().getFullName() + ". Checked out at " + a.getCheckOutTime() + ".");
            memberId.setText("");
            refresh();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            show(DENIED, ex.getMessage());
        }
    }

    private void show(Color color, String message) {
        banner.setBackground(color);
        banner.setForeground(Color.WHITE);
        banner.setText(message);
    }
}
