package gym.model;

import java.io.Serializable;
import java.time.LocalDateTime;

/** A message shown to a member. Owned by M (core); minimal version. */
public class Notification implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String message;
    private final LocalDateTime sentDate;

    public Notification(String message) {
        this.message = message;
        this.sentDate = LocalDateTime.now();
    }

    public String getMessage() { return message; }
    public LocalDateTime getSentDate() { return sentDate; }
}
