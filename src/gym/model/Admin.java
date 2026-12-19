package gym.model;

import java.time.LocalDate;

/** A staff member who manages the gym. */
public class Admin extends Staff {
    private static final long serialVersionUID = 1L;
    private int roleLevel;

    public Admin(int staffId, String fullName, String phone, String email, String gender, LocalDate dateOfBirth,
                 LocalDate hireDate, double salary, int shiftHours, int roleLevel) {
        super(staffId, fullName, phone, email, gender, dateOfBirth, hireDate, salary, shiftHours);
        this.roleLevel = roleLevel;
    }

    public int getRoleLevel() { return roleLevel; }

    @Override
    public String[] getDashboardTabs() {
        return new String[]{"Members", "Trainers", "Plans", "Payments", "Classes", "Check-In", "Equipment"};
    }
}
