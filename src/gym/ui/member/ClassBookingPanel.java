package gym.ui.member;

import gym.model.Booking;
import gym.model.GymClass;
import gym.model.Member;
import gym.model.enums.BookingStatus;
import gym.service.BookingService;
import gym.service.ClassService;
import gym.ui.Forms;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/** Member screen: the class schedule with Book (UC-04 Book Class) and "My Bookings" with Cancel. */
public class ClassBookingPanel extends JPanel {
    private static final DateTimeFormatter BOOKED_AT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private final ClassService classService = new ClassService();
    private final BookingService bookingService = new BookingService();
    private final Member member;
    private final DefaultTableModel classModel =
            Forms.readOnlyModel("Class", "Trainer", "Room", "Time", "Seats left", "Status", "You");
    private final JTable classTable = new JTable(classModel);
    private final DefaultTableModel bookingModel =
            Forms.readOnlyModel("Class", "Time", "Room", "Status", "Waitlist #", "Booked at");
    private final JTable bookingTable = new JTable(bookingModel);
    private List<GymClass> classes = new ArrayList<>();
    private List<Booking> bookings = new ArrayList<>();

    public ClassBookingPanel(Member member) {
        super(new BorderLayout(5, 5));
        this.member = member;
        classTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        bookingTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JButton book = new JButton("Book Class");
        JButton refresh = new JButton("Refresh");
        book.addActionListener(e -> book());
        refresh.addActionListener(e -> refresh());
        JPanel top = section("Class schedule", classTable, book, refresh);

        JButton cancel = new JButton("Cancel Booking");
        cancel.addActionListener(e -> cancel());
        JPanel bottom = section("My Bookings", bookingTable, cancel);

        JPanel center = new JPanel(new GridLayout(2, 1, 5, 5));
        center.add(top);
        center.add(bottom);
        add(center, BorderLayout.CENTER);
        refresh();
    }

    public void refresh() {
        classes = classService.getBookable();
        classModel.setRowCount(0);
        for (GymClass c : classes) {
            Booking mine = bookingService.activeBooking(member, c);
            classModel.addRow(new Object[]{c.getTitle(), Forms.text(c.getTrainer()), c.getRoom(), c.getSchedule(),
                    c.getAvailableSeats() + " of " + c.getMaxCapacity(), c.getStatus(), mine == null ? "" : mine.getStatus()});
        }
        bookings = bookingService.getBookingsOf(member);
        bookingModel.setRowCount(0);
        for (Booking b : bookings) {
            GymClass c = b.getGymClass();
            int pos = bookingService.waitlistPosition(b);
            bookingModel.addRow(new Object[]{c.getTitle(), c.getSchedule(), c.getRoom(), b.getStatus(),
                    pos == 0 ? "" : pos, b.getBookingDate().format(BOOKED_AT)});
        }
    }

    private void book() {
        int row = classTable.getSelectedRow();
        if (row < 0) {
            Forms.error(this, "Select a class in the schedule first.");
            return;
        }
        GymClass c = classes.get(classTable.convertRowIndexToModel(row));
        try {
            Booking b = bookingService.book(member, c);
            refresh();
            if (b.getStatus() == BookingStatus.CONFIRMED) {
                Forms.info(this, "Booked: " + c.getTitle() + " (" + c.getSchedule() + ").");
            } else {
                Forms.info(this, c.getTitle() + " is full. You are number " + bookingService.waitlistPosition(b)
                        + " on the waiting list and will be told when a seat opens.");
            }
        } catch (IllegalArgumentException | IllegalStateException ex) {
            Forms.error(this, ex.getMessage());
        }
    }

    private void cancel() {
        int row = bookingTable.getSelectedRow();
        if (row < 0) {
            Forms.error(this, "Select one of your bookings first.");
            return;
        }
        Booking b = bookings.get(bookingTable.convertRowIndexToModel(row));
        if (!b.isActive()) {
            Forms.error(this, "This booking is already cancelled.");
            return;
        }
        if (Forms.confirm(this, "Cancel your booking for " + b.getGymClass().getTitle() + "?")) {
            Forms.run(this, () -> bookingService.cancel(member, b));
            refresh();
        }
    }

    /** A titled box: the table, then its buttons underneath. */
    private static JPanel section(String title, JTable table, JButton... buttons) {
        JPanel p = new JPanel(new BorderLayout(5, 5));
        p.setBorder(BorderFactory.createTitledBorder(title));
        JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
        for (JButton b : buttons) row.add(b);
        p.add(new JScrollPane(table), BorderLayout.CENTER);
        p.add(row, BorderLayout.SOUTH);
        return p;
    }
}
