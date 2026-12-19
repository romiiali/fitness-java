package gym.ui;

import gym.model.User;
import gym.service.AuthService;

import javax.swing.*;
import java.awt.*;

/** The first window: username and password. */
public class LoginFrame extends JFrame {
    private final AuthService authService = new AuthService();
    private final JTextField usernameField = new JTextField(15);
    private final JPasswordField passwordField = new JPasswordField(15);
    private final JLabel errorLabel = new JLabel(" ");

    public LoginFrame() {
        setTitle("Gym Management System - Login");
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JLabel title = new JLabel("Gym Management System", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        errorLabel.setForeground(Color.RED);

        JButton loginButton = new JButton("Login");
        loginButton.addActionListener(e -> login());
        getRootPane().setDefaultButton(loginButton); // the Enter key also clicks Login

        JPanel bottom = new JPanel(new GridLayout(2, 1, 5, 5));
        bottom.add(errorLabel);
        bottom.add(loginButton);

        JPanel page = new JPanel(new BorderLayout(10, 10));
        page.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        page.add(title, BorderLayout.NORTH);
        page.add(Forms.grid("Username:", usernameField, "Password:", passwordField), BorderLayout.CENTER);
        page.add(bottom, BorderLayout.SOUTH);
        add(page);

        setSize(420, 270);
        setLocationRelativeTo(null); // center of the screen
    }

    private void login() {
        try {
            String password = new String(passwordField.getPassword());
            User user = authService.login(usernameField.getText(), password);
            new MainFrame(user).setVisible(true);
            dispose(); // close the login window
        } catch (IllegalArgumentException ex) {
            errorLabel.setText(ex.getMessage());
            passwordField.setText("");
        }
    }
}
