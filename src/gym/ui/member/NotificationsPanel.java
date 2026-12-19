package gym.ui.member;

import gym.model.Member;
import gym.model.Notification;
import gym.ui.Forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.List;

/** Member screen: the member's messages, newest first. */
public class NotificationsPanel extends JPanel {
    private final Member member;
    private final DefaultTableModel model = Forms.readOnlyModel("Date", "Message");

    public NotificationsPanel(Member member) {
        this.member = member;
        setLayout(new BorderLayout());

        JTable table = new JTable(model);
        table.getColumnModel().getColumn(0).setPreferredWidth(150);
        table.getColumnModel().getColumn(1).setPreferredWidth(800);
        add(new JScrollPane(table), BorderLayout.CENTER);
        showMessages();
    }

    private void showMessages() {
        DateTimeFormatter format = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        List<Notification> list = member.getNotifications();

        // new messages are added at the end, so we start from the last one
        for (int i = list.size() - 1; i >= 0; i--) {
            Notification n = list.get(i);
            model.addRow(new Object[]{n.getSentDate().format(format), n.getMessage()});
        }
    }
}
