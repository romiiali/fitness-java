package gym.ui.admin;

import gym.model.Booking;
import gym.model.GymClass;
import gym.model.Room;
import gym.model.Schedule;
import gym.model.Trainer;
import gym.service.BookingService;
import gym.service.ClassService;
import gym.service.TrainerService;
import gym.ui.Forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Admin screen: the class schedule with create, edit, cancel and complete. MyClassesPanel reuses it for trainers. */
public class ClassesPanel extends JPanel {
    private static final DateTimeFormatter BOOKED_AT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final ClassService classService = new ClassService();
    private final BookingService bookingService = new BookingService();
    private final TrainerService trainerService = new TrainerService();
    private final Trainer onlyTrainer; // null = admin sees every class
    private final DefaultTableModel model =
            Forms.readOnlyModel("ID", "Class", "Trainer", "Room", "Time", "Booked", "Waitlist", "Status");
    private final JTable table = new JTable(model);
    private List<GymClass> shown = new ArrayList<>();

    public ClassesPanel() { this(null); }

    /** trainer != null: only that trainer's classes, and new classes are always theirs. */
    protected ClassesPanel(Trainer trainer) {
        super(new BorderLayout(5, 5));
        this.onlyTrainer = trainer;
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel buttons = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton create = new JButton("New Class");
        JButton edit = new JButton("Edit");
        JButton bookings = new JButton("View Bookings");
        JButton cancel = new JButton("Cancel Class");
        JButton complete = new JButton("Mark Completed");
        JButton refresh = new JButton("Refresh");
        buttons.add(create);
        buttons.add(edit);
        buttons.add(bookings);
        buttons.add(cancel);
        buttons.add(complete);
        buttons.add(refresh);
        create.addActionListener(e -> openEditor(null));
        edit.addActionListener(e -> {
            GymClass c = selected();
            if (c != null) openEditor(c);
        });
        bookings.addActionListener(e -> showBookings());
        cancel.addActionListener(e -> cancelClass());
        complete.addActionListener(e -> completeClass());
        refresh.addActionListener(e -> refresh());

        add(new JScrollPane(table), BorderLayout.CENTER);
        add(buttons, BorderLayout.SOUTH);
        refresh();
    }

    public void refresh() {
        shown = onlyTrainer == null ? classService.getAll() : classService.getByTrainer(onlyTrainer);
        model.setRowCount(0);
        for (GymClass c : shown) {
            model.addRow(new Object[]{c.getClassId(), c.getTitle(), Forms.text(c.getTrainer()), c.getRoom(),
                    c.getSchedule(), c.getConfirmedCount() + "/" + c.getMaxCapacity(), c.getWaitlist().size(), c.getStatus()});
        }
    }

    private GymClass selected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            Forms.error(this, "Select a class first.");
            return null;
        }
        return shown.get(table.convertRowIndexToModel(row));
    }

    /** One form for New Class (c == null) and Edit. */
    private void openEditor(GymClass c) {
        JTextField title = new JTextField(c == null ? "" : c.getTitle(), 20);
        JTextField description = new JTextField(c == null ? "" : c.getDescription(), 20);
        JComboBox<Trainer> trainer = new JComboBox<>();
        if (onlyTrainer != null) {
            trainer.addItem(onlyTrainer);
            trainer.setEnabled(false); // a trainer schedules their own classes
        } else {
            trainerService.getAll().forEach(trainer::addItem);
        }
        JComboBox<Room> room = new JComboBox<>(classService.getRooms().toArray(new Room[0]));
        room.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                Room r = (Room) value;
                String text = r == null ? "" : r.getRoomName() + " (" + r.getCapacity() + " people, floor " + r.getFloor() + ")";
                return super.getListCellRendererComponent(list, text, index, sel, focus);
            }
        });
        JComboBox<DayOfWeek> day = new JComboBox<>(DayOfWeek.values());
        day.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean sel, boolean focus) {
                String text = value == null ? "" : ((DayOfWeek) value).getDisplayName(TextStyle.FULL, Locale.ENGLISH);
                return super.getListCellRendererComponent(list, text, index, sel, focus);
            }
        });
        JComboBox<LocalTime> start = new JComboBox<>(times(LocalTime.of(6, 0), LocalTime.of(22, 30)));
        JComboBox<LocalTime> end = new JComboBox<>(times(LocalTime.of(6, 30), LocalTime.of(23, 0)));
        JTextField capacity = new JTextField(c == null ? "" : String.valueOf(c.getMaxCapacity()), 6);
        if (c == null) {
            start.setSelectedItem(LocalTime.of(18, 0));
            end.setSelectedItem(LocalTime.of(19, 0));
        } else {
            Schedule s = c.getSchedule();
            trainer.setSelectedItem(c.getTrainer());
            room.setSelectedItem(c.getRoom());
            day.setSelectedItem(s.getDayOfWeek());
            start.setSelectedItem(s.getStartTime());
            end.setSelectedItem(s.getEndTime());
        }
        JPanel form = Forms.grid("Title:", title, "Description:", description, "Trainer:", trainer, "Room:", room,
                "Day:", day, "Start:", start, "End:", end, "Capacity:", capacity);

        boolean ok = Forms.showForm(this, c == null ? "New Class" : "Edit Class #" + c.getClassId(), form, () -> {
            Trainer t = (Trainer) trainer.getSelectedItem();
            Room r = (Room) room.getSelectedItem();
            DayOfWeek d = (DayOfWeek) day.getSelectedItem();
            LocalTime from = (LocalTime) start.getSelectedItem();
            LocalTime to = (LocalTime) end.getSelectedItem();
            if (c == null) {
                classService.create(title.getText(), description.getText(), t, r, d, from, to, capacity.getText());
            } else {
                classService.update(c, title.getText(), description.getText(), t, r, d, from, to, capacity.getText());
            }
        });
        if (ok) refresh();
    }

    /** Who booked the class and who is waiting, in order. */
    private void showBookings() {
        GymClass c = selected();
        if (c == null) return;
        DefaultTableModel m = Forms.readOnlyModel("Member", "Status", "Waitlist #", "Booked at");
        for (Booking b : c.getBookings()) {
            int pos = bookingService.waitlistPosition(b);
            m.addRow(new Object[]{b.getMember().getFullName(), b.getStatus(), pos == 0 ? "" : pos,
                    b.getBookingDate().format(BOOKED_AT)});
        }
        JScrollPane pane = new JScrollPane(new JTable(m));
        pane.setPreferredSize(new Dimension(460, 180));
        JOptionPane.showMessageDialog(this, pane, c.getTitle() + ": " + c.getConfirmedCount() + "/"
                + c.getMaxCapacity() + " booked, " + c.getWaitlist().size() + " waiting", JOptionPane.PLAIN_MESSAGE);
    }

    private void cancelClass() {
        GymClass c = selected();
        if (c == null) return;
        if (Forms.confirm(this, "Cancel " + c.getTitle() + "? Its bookings are cancelled and the members are notified.")) {
            Forms.run(this, () -> classService.cancel(c));
            refresh();
        }
    }

    private void completeClass() {
        GymClass c = selected();
        if (c == null) return;
        if (Forms.confirm(this, "Mark " + c.getTitle() + " as completed?")) {
            Forms.run(this, () -> classService.complete(c));
            refresh();
        }
    }

    /** Times every 30 minutes from first to last. */
    private static LocalTime[] times(LocalTime first, LocalTime last) {
        List<LocalTime> list = new ArrayList<>();
        for (LocalTime t = first; !t.isAfter(last); t = t.plusMinutes(30)) list.add(t);
        return list.toArray(new LocalTime[0]);
    }
}
