package gym;

import gym.service.DefaultData;
import gym.service.PaymentService;
import gym.service.SubscriptionService;
import gym.ui.Forms;
import gym.ui.LoginFrame;

import javax.swing.SwingUtilities;

/** The program starts here. */
public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> start());
    }

    private static void start() {
        try {
            new DefaultData().createIfNeeded();

            SubscriptionService subscriptions = new SubscriptionService(new PaymentService());
            subscriptions.sendExpiryReminders();

            new LoginFrame().setVisible(true);
        } catch (IllegalArgumentException | IllegalStateException ex) {
            // for example, the data file could not be read or saved
            Forms.error(null, ex.getMessage());
            System.exit(1);
        }
    }
}
