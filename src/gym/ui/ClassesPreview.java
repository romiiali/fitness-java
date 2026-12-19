package gym.ui;

import gym.model.GymClass;
import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.Notification;
import gym.model.Room;
import gym.model.Trainer;
import gym.service.BookingService;
import gym.service.CheckInService;
import gym.service.ClassService;
import gym.service.MemberService;
import gym.service.PaymentService;
import gym.service.SubscriptionService;
import gym.service.TrainerService;
import gym.ui.admin.CheckInPanel;
import gym.ui.admin.ClassesPanel;
import gym.ui.member.ClassBookingPanel;
import gym.ui.trainer.MyClassesPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.File;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * O's test window: opens the class, booking and check-in screens with sample data, so they can be
 * tried and screenshotted before the main window exists. It uses a temporary data file and never
 * touches data/gym.dat. Run this class from IntelliJ.
 */
public class ClassesPreview {
    public static void main(String[] args) {
        // must run before anything uses DataStore: a fresh temporary file each run
        File file = new File(System.getProperty("java.io.tmpdir"), "gym-preview-" + System.nanoTime() + ".dat");
        file.deleteOnExit();
        System.setProperty("gym.data", file.getPath());
        SwingUtilities.invokeLater(ClassesPreview::open);
    }

    private static void open() {
        MemberService members = new MemberService();
        TrainerService trainers = new TrainerService();
        ClassService classes = new ClassService();
        BookingService bookings = new BookingService();
        CheckInService checkIns = new CheckInService();

        Trainer karim = trainers.add("Karim Adel", "01012345678", "karim@gym.com", "Male", "1990-04-12",
                "9000", "8", "Yoga", "ACE", "6", "karim", "trainer1");
        Trainer mona = trainers.add("Mona Samir", "01098765432", "mona@gym.com", "Female", "1993-09-03",
                "8500", "8", "Spinning", "NASM", "4", "mona", "trainer2");
        Member youssef = members.register("Youssef Ali", "01111111111", "youssef@mail.com", "Male", "2001-02-10",
                "01211111111", "Build muscle", "youssef", "member1");
        Member sara = members.register("Sara Hassan", "01122222222", "sara@mail.com", "Female", "1999-07-21",
                "01222222222", "Lose weight", "sara", "member2");
        Member nour = members.register("Nour Khaled", "01133333333", "nour@mail.com", "Female", "2002-11-05",
                "01233333333", "Flexibility", "nour", "member3");
        Member ahmed = members.register("Ahmed Tarek", "01144444444", "ahmed@mail.com", "Male", "1997-03-30",
                "01244444444", "Endurance", "ahmed", "member4");
        SubscriptionService subscriptions = new SubscriptionService(new PaymentService());
        MembershipPlan plan = subscriptions.createPlan("Monthly", 1, 500);
        for (Member m : List.of(youssef, sara, nour, ahmed)) {
            subscriptions.assignSubscription(m, plan); // booking and check-in need a subscription
        }
        members.deactivate(ahmed); // so Check In shows Deny Entry

        List<Room> rooms = classes.getRooms(); // Studio A, Studio B, Spin Room
        GymClass yoga = classes.create("Morning Yoga", "Stretch and breathe", karim, rooms.get(0),
                DayOfWeek.MONDAY, LocalTime.of(8, 0), LocalTime.of(9, 0), "20");
        classes.create("Core Strength", "Abs and back", karim, rooms.get(1),
                DayOfWeek.TUESDAY, LocalTime.of(19, 0), LocalTime.of(20, 0), "15");
        GymClass spin = classes.create("Spin Express", "Indoor cycling", mona, rooms.get(2),
                DayOfWeek.WEDNESDAY, LocalTime.of(18, 0), LocalTime.of(19, 0), "12");
        GymClass hiit = classes.create("HIIT Blast", "Only 2 places, to show the waiting list", mona, rooms.get(1),
                DayOfWeek.SATURDAY, LocalTime.of(10, 0), LocalTime.of(11, 0), "2");
        bookings.book(youssef, yoga);
        bookings.book(sara, spin);
        bookings.book(youssef, hiit);
        bookings.book(sara, hiit);   // HIIT Blast is now FULL
        bookings.book(nour, hiit);   // WAITLISTED, number 1
        checkIns.checkIn(String.valueOf(youssef.getMemberId()));

        ClassesPanel adminClasses = new ClassesPanel();
        CheckInPanel checkIn = new CheckInPanel();
        MyClassesPanel trainerClasses = new MyClassesPanel(karim);
        ClassBookingPanel youssefBooking = new ClassBookingPanel(youssef);
        ClassBookingPanel nourBooking = new ClassBookingPanel(nour);
        DefaultTableModel notices = Forms.readOnlyModel("Member", "Sent", "Message");
        List<Member> sample = List.of(youssef, sara, nour, ahmed);
        Runnable showNotices = () -> {
            notices.setRowCount(0);
            DateTimeFormatter time = DateTimeFormatter.ofPattern("HH:mm:ss");
            for (Member m : sample) {
                for (Notification n : m.getNotifications()) {
                    notices.addRow(new Object[]{m.getFullName(), n.getSentDate().format(time), n.getMessage()});
                }
            }
        };
        showNotices.run();

        JTabbedPane tabs = new JTabbedPane();
        tabs.addTab("Classes (Admin)", adminClasses);
        tabs.addTab("Check-In (Admin)", checkIn);
        tabs.addTab("My Classes (Trainer " + karim.getFullName() + ")", trainerClasses);
        tabs.addTab("Book Classes (" + youssef.getFullName() + ")", youssefBooking);
        tabs.addTab("Book Classes (" + nour.getFullName() + ")", nourBooking);
        JTable noticeTable = new JTable(notices);
        noticeTable.getColumnModel().getColumn(0).setPreferredWidth(130);
        noticeTable.getColumnModel().getColumn(1).setPreferredWidth(70);
        noticeTable.getColumnModel().getColumn(2).setPreferredWidth(820);
        tabs.addTab("Notifications sent", new JScrollPane(noticeTable));
        Runnable[] refresh = {adminClasses::refresh, checkIn::refresh, trainerClasses::refresh,
                youssefBooking::refresh, nourBooking::refresh, showNotices};
        tabs.addChangeListener(e -> refresh[tabs.getSelectedIndex()].run()); // each tab shows the latest data

        JLabel ids = new JLabel(" Sample member IDs for Check-In: " + youssef.getMemberId() + " Youssef, "
                + sara.getMemberId() + " Sara, " + nour.getMemberId() + " Nour, " + ahmed.getMemberId()
                + " Ahmed (inactive, so entry is denied)");
        JFrame f = new JFrame("Gym Management System - classes, booking and check-in (preview)");
        f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        f.add(tabs, BorderLayout.CENTER);
        f.add(ids, BorderLayout.SOUTH);
        f.setSize(1050, 620);
        f.setLocationRelativeTo(null);
        f.setVisible(true);
    }
}
