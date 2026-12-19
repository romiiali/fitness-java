package gym.service;

/**
 * Thrown when a member may not enter the gym (UC-03 «extend» Deny Entry). The message is the reason.
 * It extends IllegalStateException, so any screen that shows errors (Forms.run) shows it too.
 */
public class EntryDeniedException extends IllegalStateException {
    private static final long serialVersionUID = 1L;

    public EntryDeniedException(String reason) { super(reason); }
}
