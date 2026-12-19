package gym.model.enums;

/** GymClass state diagram: SCHEDULED <-> FULL while bookings change, then CANCELLED or COMPLETED (final). */
public enum ClassStatus { SCHEDULED, FULL, CANCELLED, COMPLETED }
