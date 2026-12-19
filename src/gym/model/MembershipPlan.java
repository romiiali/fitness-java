package gym.model;

import java.io.Serializable;

public class MembershipPlan implements Serializable {
    private static final long serialVersionUID = 1L;

    private int planId;
    private String name;
    private int durationMonths;
    private double price;

    public MembershipPlan(int planId, String name, int durationMonths, double price) {
        this.planId = planId;
        this.name = name;
        this.durationMonths = durationMonths;
        this.price = price;
    }

    public int getPlanId() {
        return planId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getDurationMonths() {
        return durationMonths;
    }

    public void setDurationMonths(int durationMonths) {
        this.durationMonths = durationMonths;
    }

    public double getPrice() {
        return price;
    }

    public void setPrice(double price) {
        this.price = price;
    }

    @Override
    public String toString() {
        return name + " (" + durationMonths + " months - " + price + ")";
    }
}
