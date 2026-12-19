package gym.model;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;

/** One visit of a member to the gym: when they checked in and when they left. */
public class Attendance implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int attendanceId;
    private final Member member; // Member "has" Attendance
    private LocalDate date;
    private LocalTime checkInTime;
    private LocalTime checkOutTime; // null until the member checks out

    public Attendance(int attendanceId, Member member) {
        this.attendanceId = attendanceId;
        this.member = member;
    }

    /** UC-03 «include» Record Check-In Time: saves today's date and the arrival time. */
    public void recordCheckIn() {
        if (checkInTime != null) throw new IllegalStateException("The check-in time is already recorded.");
        LocalDateTime now = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        date = now.toLocalDate();
        checkInTime = now.toLocalTime();
    }

    /** Saves the leaving time. */
    public void recordCheckOut() {
        if (checkInTime == null) throw new IllegalStateException("The member has not checked in yet.");
        if (checkOutTime != null) throw new IllegalStateException("The check-out time is already recorded.");
        checkOutTime = LocalTime.now().truncatedTo(ChronoUnit.SECONDS);
    }

    /** True while the member is inside the gym (checked in, not checked out). */
    public boolean isOpen() { return checkInTime != null && checkOutTime == null; }

    public int getAttendanceId() { return attendanceId; }
    public Member getMember() { return member; }
    public LocalDate getDate() { return date; }
    public LocalTime getCheckInTime() { return checkInTime; }
    public LocalTime getCheckOutTime() { return checkOutTime; }
}
