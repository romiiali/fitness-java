package gym.model;

import gym.model.enums.Role;

import java.io.Serializable;

/** Login account linked to a Person. Owned by M (core); minimal version. */
public class User implements Serializable {
    private static final long serialVersionUID = 1L;
    private final String username;
    private String passwordHash;
    private final Role role;
    private final Person person;

    public User(String username, String passwordHash, Role role, Person person) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
        this.person = person;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public Role getRole() { return role; }
    public Person getPerson() { return person; }
    public void changePasswordHash(String newHash) { this.passwordHash = newHash; }
}
