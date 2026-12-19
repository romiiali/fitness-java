package gym.model;

import java.time.LocalDate;

public class Trainer extends Staff {
    private static final long serialVersionUID = 1L;
    private String specialization;
    private String certification;
    private int experienceYears;

    public Trainer(int staffId, String fullName, String phone, String email, String gender, LocalDate dateOfBirth,
                   LocalDate hireDate, double salary, int shiftHours,
                   String specialization, String certification, int experienceYears) {
        super(staffId, fullName, phone, email, gender, dateOfBirth, hireDate, salary, shiftHours);
        updateTrainerDetails(specialization, certification, experienceYears);
    }

    public void updateTrainerDetails(String specialization, String certification, int experienceYears) {
        this.specialization = specialization;
        this.certification = certification;
        this.experienceYears = experienceYears;
    }

    @Override
    public String[] getDashboardTabs() {
        return new String[]{"My Members", "Workout Plans", "My Classes"};
    }

    public String getSpecialization() { return specialization; }
    public String getCertification() { return certification; }
    public int getExperienceYears() { return experienceYears; }
}
