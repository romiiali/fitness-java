package gym.model;

import java.time.LocalDate;

/** Base class for gym employees. Owned by M (core); minimal version. */
public abstract class Staff extends Person {
    private static final long serialVersionUID = 1L;
    private final int staffId;
    private final LocalDate hireDate;
    private double salary;
    private int shiftHours;

    protected Staff(int staffId, String fullName, String phone, String email, String gender,
                    LocalDate dateOfBirth, LocalDate hireDate, double salary, int shiftHours) {
        super(fullName, phone, email, gender, dateOfBirth);
        this.staffId = staffId;
        this.hireDate = hireDate;
        this.salary = salary;
        this.shiftHours = shiftHours;
    }

    public int getStaffId() { return staffId; }
    public LocalDate getHireDate() { return hireDate; }
    public double getSalary() { return salary; }
    public int getShiftHours() { return shiftHours; }
    public void setSalary(double salary) { this.salary = salary; }
    public void setShiftHours(int shiftHours) { this.shiftHours = shiftHours; }
}
