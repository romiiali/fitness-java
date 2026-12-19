package gym.service;

import gym.data.DataStore;
import gym.model.Attendance;
import gym.model.Member;
import gym.util.Validator;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** UC-03 Check In Member, check-out and the attendance history. */
public class CheckInService {
    private final DataStore store = DataStore.getInstance();

    /**
     * UC-03 Check In Member: «include» Verify Subscription, then «include» Record Check-In Time.
     * Throws EntryDeniedException with the reason for «extend» Deny Entry.
     */
    public Attendance checkIn(String memberId) {
        Member m = findMember(memberId);
        String reason = SubscriptionCheck.whyNotAllowed(m);
        if (reason != null) throw new EntryDeniedException(m.getFullName() + ": " + reason + ".");
        if (openVisitToday(m) != null) throw new IllegalArgumentException(m.getFullName() + " is already checked in.");

        Attendance a = new Attendance(store.nextId(), m);
        a.recordCheckIn();
        store.getAttendances().add(a);
        store.save();
        return a;
    }

    /** Records when the member leaves (today's open visit). */
    public Attendance checkOut(String memberId) {
        Member m = findMember(memberId);
        Attendance a = openVisitToday(m);
        if (a == null) throw new IllegalArgumentException(m.getFullName() + " is not checked in today.");
        a.recordCheckOut();
        store.save();
        return a;
    }

    /** Every visit, newest first. */
    public List<Attendance> getHistory() {
        List<Attendance> list = new ArrayList<>(store.getAttendances());
        Collections.reverse(list); // visits are added in time order
        return list;
    }

    /** One member's visits, newest first. */
    public List<Attendance> getHistoryOf(Member m) {
        return getHistory().stream().filter(a -> a.getMember() == m).toList();
    }

    /** Finds a member by the ID the admin typed. */
    public Member findMember(String memberId) {
        int id = Validator.positiveInt(memberId, "Member ID");
        for (Member m : store.getMembers()) {
            if (m.getMemberId() == id) return m;
        }
        throw new IllegalArgumentException("No member with ID " + id + ".");
    }

    /** A visit from an earlier day that was never closed does not block today's check-in. */
    private Attendance openVisitToday(Member m) {
        for (Attendance a : store.getAttendances()) {
            if (a.getMember() == m && a.isOpen() && a.getDate().equals(LocalDate.now())) return a;
        }
        return null;
    }
}
