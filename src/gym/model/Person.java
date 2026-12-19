package gym.model;

import java.io.Serializable;
import java.time.LocalDate;

/** Base class for every person in the system (Member and Staff). */
public abstract class Person implements Serializable {
    private static final long serialVersionUID = 1L;
    private String fullName;
    private String phone;
    private String email;
    private String gender;
    private LocalDate dateOfBirth;

    protected Person(String fullName, String phone, String email, String gender, LocalDate dateOfBirth) {
        updateProfile(fullName, phone, email, gender, dateOfBirth);
    }

    public void updateProfile(String fullName, String phone, String email, String gender, LocalDate dateOfBirth) {
        this.fullName = fullName;
        this.phone = phone;
        this.email = email;
        this.gender = gender;
        this.dateOfBirth = dateOfBirth;
    }

    /** The names of the tabs this person sees after login. Each role returns its own list. */
    public abstract String[] getDashboardTabs();

    public String getFullName() { return fullName; }
    public String getPhone() { return phone; }
    public String getEmail() { return email; }
    public String getGender() { return gender; }
    public LocalDate getDateOfBirth() { return dateOfBirth; }

    @Override
    public String toString() { return fullName; }
}
