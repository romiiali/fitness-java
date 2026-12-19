package gym.model;

import gym.model.enums.BookingStatus;

import java.io.Serializable;
import java.time.LocalDateTime;

/**
 * A member's place in a gym class. Booking state diagram: starts CONFIRMED or WAITLISTED,
 * WAITLISTED -> CONFIRMED when a seat opens, and either one -> CANCELLED.
 */
public class Booking implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int bookingId;
    private final LocalDateTime bookingDate;
    private BookingStatus status;
    private final Member member;     // Member "makes" Booking
    private final GymClass gymClass; // Booking "is for" GymClass

    public Booking(int bookingId, Member member, GymClass gymClass, BookingStatus status) {
        if (status == BookingStatus.CANCELLED)
            throw new IllegalArgumentException("A new booking is either CONFIRMED or WAITLISTED.");
        this.bookingId = bookingId;
        this.member = member;
        this.gymClass = gymClass;
        this.status = status;
        this.bookingDate = LocalDateTime.now();
    }

    /** WAITLISTED -> CONFIRMED (a seat became free) */
    public void confirm() {
        if (status != BookingStatus.WAITLISTED) throw new IllegalStateException("Only a waitlisted booking can be confirmed.");
        status = BookingStatus.CONFIRMED;
    }

    /** CONFIRMED or WAITLISTED -> CANCELLED */
    public void cancel() {
        if (status == BookingStatus.CANCELLED) throw new IllegalStateException("This booking is already cancelled.");
        status = BookingStatus.CANCELLED;
    }

    /** Still holds a seat or a place on the waiting list. */
    public boolean isActive() { return status != BookingStatus.CANCELLED; }

    public int getBookingId() { return bookingId; }
    public LocalDateTime getBookingDate() { return bookingDate; }
    public BookingStatus getStatus() { return status; }
    public Member getMember() { return member; }
    public GymClass getGymClass() { return gymClass; }

    @Override
    public String toString() { return gymClass.getTitle() + " (" + status + ")"; }
}
