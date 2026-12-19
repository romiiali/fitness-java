package gym.ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;

/** Small Swing helpers shared by the panels. */
public final class Forms {
    private Forms() { }

    /** Table model whose cells cannot be edited by the user. */
    public static DefaultTableModel readOnlyModel(String... columns) {
        return new DefaultTableModel(columns, 0) {
            @Override public boolean isCellEditable(int row, int col) { return false; }
        };
    }

    /** Two-column label/field grid. */
    public static JPanel grid(Object... labelAndField) {
        JPanel p = new JPanel(new GridBagLayout());
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(3, 3, 3, 3);
        c.anchor = GridBagConstraints.WEST;
        for (int i = 0; i < labelAndField.length; i += 2) {
            c.gridy = i / 2;
            c.gridx = 0; c.weightx = 0; c.fill = GridBagConstraints.NONE;
            JLabel label = new JLabel(labelAndField[i].toString());
            Component field = (Component) labelAndField[i + 1];
            label.setLabelFor(field);
            p.add(label, c);
            c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
            p.add(field, c);
        }
        return p;
    }

    /**
     * Shows the form in an OK/Cancel dialog and runs the action on OK.
     * If the action throws IllegalArgumentException the message is shown and the form opens again
     * with the values the user typed. Returns true if the action succeeded.
     */
    public static boolean showForm(Component parent, String title, JComponent form, Runnable action) {
        while (true) {
            int choice = JOptionPane.showConfirmDialog(parent, form, title,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return false;
            try {
                action.run();
                return true;
            } catch (IllegalArgumentException | IllegalStateException ex) {
                error(parent, ex.getMessage());
            }
        }
    }

    public static void error(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    public static void info(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Done", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirm(Component parent, String message) {
        return JOptionPane.showConfirmDialog(parent, message, "Confirm",
                JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }

    /** Runs an action from a button and shows any validation error. */
    public static void run(Component parent, Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException | IllegalStateException ex) {
            error(parent, ex.getMessage());
        }
    }

    public static String text(Object value) { return value == null ? "" : value.toString(); }
}
