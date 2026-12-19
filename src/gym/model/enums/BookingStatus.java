package gym.model.enums;

/** Booking state diagram: starts CONFIRMED (free seat) or WAITLISTED (class full), WAITLISTED -> CONFIRMED, either -> CANCELLED. */
public enum BookingStatus { CONFIRMED, WAITLISTED, CANCELLED }
