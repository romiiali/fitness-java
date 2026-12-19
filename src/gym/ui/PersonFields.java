package gym.ui;

import gym.model.Person;

import javax.swing.*;

/** The personal fields every Person form has (name, phone, email, gender, date of birth). */
public class PersonFields {
    public final JTextField fullName = new JTextField(20);
    public final JTextField phone = new JTextField(20);
    public final JTextField email = new JTextField(20);
    public final JComboBox<String> gender = new JComboBox<>(new String[]{"Male", "Female"});
    public final JTextField dateOfBirth = new JTextField(20);

    public PersonFields() {
        dateOfBirth.setToolTipText("yyyy-MM-dd");
    }

    public void fill(Person p) {
        fullName.setText(p.getFullName());
        phone.setText(p.getPhone());
        email.setText(p.getEmail());
        gender.setSelectedItem(p.getGender());
        dateOfBirth.setText(Forms.text(p.getDateOfBirth()));
    }

    public String genderValue() { return (String) gender.getSelectedItem(); }

    /** Label/field pairs for Forms.grid. */
    public Object[] rows() {
        return new Object[]{"Full name:", fullName, "Phone:", phone, "Email:", email,
                "Gender:", gender, "Date of birth (yyyy-MM-dd):", dateOfBirth};
    }
}
