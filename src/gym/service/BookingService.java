package gym.service;

import gym.data.DataStore;
import gym.model.Booking;
import gym.model.GymClass;
import gym.model.Member;
import gym.model.enums.BookingStatus;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** UC-04 Book Class, the waiting list and cancellations. */
public class BookingService {
    private final DataStore store = DataStore.getInstance();
    private final NotificationService notifications = new NotificationService();

    /**
     * UC-04 Book Class. The member must be allowed to book (active subscription). If the class is full
     * the booking goes on the waiting list («extend» Join Waiting List). The member is notified either way.
     */
    public Booking book(Member member, GymClass c) {
        if (c == null) throw new IllegalArgumentException("Select a class.");
        if (!c.isActive())
            throw new IllegalArgumentException("This class is " + c.getStatus().name().toLowerCase() + " and cannot be booked.");
        String reason = SubscriptionCheck.whyNotAllowed(member);
        if (reason != null) throw new IllegalArgumentException("You cannot book a class: " + reason + ".");
        if (activeBooking(member, c) != null) throw new IllegalArgumentException("You already booked " + c.getTitle() + ".");

        BookingStatus status = c.isFull() ? BookingStatus.WAITLISTED : BookingStatus.CONFIRMED;
        Booking b = new Booking(store.nextId(), member, c, status);
        c.addBooking(b);
        if (status == BookingStatus.CONFIRMED) {
            notifications.send(member, "Booking confirmed: " + c.getTitle() + " (" + c.getSchedule() + ", " + c.getRoom() + ").");
        } else {
            notifications.send(member, c.getTitle() + " is full. You are number " + waitlistPosition(b) + " on the waiting list.");
        }
        store.save();
        return b;
    }

    /** Cancels the member's own booking. If it held a seat, the first waitlisted member gets it. */
    public void cancel(Member member, Booking b) {
        if (b == null) throw new IllegalArgumentException("Select a booking.");
        if (b.getMember() != member) throw new IllegalArgumentException("You can only cancel your own bookings.");
        b.cancel();
        notifications.send(member, "Booking cancelled: " + b.getGymClass().getTitle() + ".");
        fillFreeSeats(b.getGymClass());
        store.save();
    }

    /** Confirms waitlisted bookings while seats are free (first come, first served) and tells those members. */
    void fillFreeSeats(GymClass c) {
        while (!c.isFull() && !c.getWaitlist().isEmpty()) {
            Booking next = c.getWaitlist().get(0);
            next.confirm();
            notifications.send(next.getMember(), "A seat opened in " + c.getTitle() + ": your booking is now confirmed.");
        }
        c.updateFullStatus();
    }

    /** All bookings of the member, newest first. */
    public List<Booking> getBookingsOf(Member member) {
        List<Booking> list = new ArrayList<>();
        for (GymClass c : store.getGymClasses()) {
            for (Booking b : c.getBookings()) {
                if (b.getMember() == member) list.add(b);
            }
        }
        list.sort(Comparator.comparing(Booking::getBookingDate).reversed());
        return list;
    }

    /** Place on the waiting list (1 = next in line), or 0 if the booking is not waitlisted. */
    public int waitlistPosition(Booking b) { return b.getGymClass().getWaitlist().indexOf(b) + 1; }

    /** The member's booking for this class that still counts (confirmed or waitlisted), or null. */
    public Booking activeBooking(Member member, GymClass c) {
        for (Booking b : c.getBookings()) {
            if (b.getMember() == member && b.isActive()) return b;
        }
        return null;
    }
}
