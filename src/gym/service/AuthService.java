package gym.service;

import gym.data.DataStore;
import gym.model.Member;
import gym.model.User;
import gym.util.PasswordHasher;
import gym.util.Validator;

/** Checks the username and password. */
public class AuthService {
    private final DataStore store = DataStore.getInstance();

    /** Returns the user if the login is correct. Otherwise throws an exception with the message to show. */
    public User login(String username, String password) {
        String name = Validator.required(username, "Username");
        String hash = PasswordHasher.hash(password);

        for (User user : store.getUsers()) {
            if (user.getUsername().equalsIgnoreCase(name) && user.getPasswordHash().equals(hash)) {
                checkActive(user);
                return user;
            }
        }
        throw new IllegalArgumentException("Wrong username or password.");
    }

    /** A deactivated member cannot log in. */
    private void checkActive(User user) {
        if (user.getPerson() instanceof Member) {
            Member member = (Member) user.getPerson();
            if (!member.isActive()) {
                throw new IllegalArgumentException("This account is deactivated. Please contact the gym.");
            }
        }
    }
}
