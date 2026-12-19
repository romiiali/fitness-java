package gym.service;

import gym.data.DataStore;
import gym.model.Person;
import gym.model.User;
import gym.model.enums.Role;
import gym.util.PasswordHasher;
import gym.util.Validator;

/** Creates and removes login accounts. Owned by M (core); minimal version used when R registers people. */
public class AccountService {
    private final DataStore store = DataStore.getInstance();

    public void checkUsernameFree(String username) {
        String u = Validator.required(username, "Username");
        boolean taken = store.getUsers().stream().anyMatch(x -> x.getUsername().equalsIgnoreCase(u));
        if (taken) throw new IllegalArgumentException("Username '" + u + "' is already taken.");
    }

    public static void checkPassword(String password) {
        if (password == null || password.length() < 6)
            throw new IllegalArgumentException("Password must be at least 6 characters.");
    }

    /** Call checkUsernameFree and checkPassword first. */
    void createAccount(String username, String password, Role role, Person person) {
        store.getUsers().add(new User(username.trim(), PasswordHasher.hash(password), role, person));
    }

    void removeAccountOf(Person person) {
        store.getUsers().removeIf(u -> u.getPerson() == person);
    }
}
