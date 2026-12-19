package gym.model;

import java.io.Serializable;
import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.format.TextStyle;
import java.util.Locale;

/** A weekly time slot of a class, e.g. Monday 18:00-19:00. */
public class Schedule implements Serializable {
    private static final long serialVersionUID = 1L;
    private final int scheduleId;
    private final DayOfWeek dayOfWeek;
    private final LocalTime startTime;
    private final LocalTime endTime;

    public Schedule(int scheduleId, DayOfWeek dayOfWeek, LocalTime startTime, LocalTime endTime) {
        if (dayOfWeek == null || startTime == null || endTime == null)
            throw new IllegalArgumentException("Choose the day, start time and end time.");
        if (!startTime.isBefore(endTime))
            throw new IllegalArgumentException("The start time must be before the end time.");
        this.scheduleId = scheduleId;
        this.dayOfWeek = dayOfWeek;
        this.startTime = startTime;
        this.endTime = endTime;
    }

    /**
     * Two slots overlap when they are on the same day and their times cross.
     * Slots that only touch (10:00-11:00 and 11:00-12:00) do not overlap.
     */
    public boolean overlaps(Schedule other) {
        return dayOfWeek == other.dayOfWeek
                && startTime.isBefore(other.endTime)
                && other.startTime.isBefore(endTime);
    }

    public int getScheduleId() { return scheduleId; }
    public DayOfWeek getDayOfWeek() { return dayOfWeek; }
    public LocalTime getStartTime() { return startTime; }
    public LocalTime getEndTime() { return endTime; }

    /** e.g. "Mon 18:00-19:00" */
    @Override
    public String toString() {
        return dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH) + " " + startTime + "-" + endTime;
    }
}
