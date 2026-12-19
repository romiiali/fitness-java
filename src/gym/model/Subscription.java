package gym.model;

import gym.model.enums.SubscriptionStatus;
import java.io.Serializable;
import java.time.LocalDate;

public class Subscription implements Serializable {
    private static final long serialVersionUID = 1L;

    private int subscriptionId;
    private int memberId;
    private int planId;
    private LocalDate startDate;
    private LocalDate endDate;
    private SubscriptionStatus status;

    public Subscription(int subscriptionId, int memberId, int planId, LocalDate startDate, LocalDate endDate) {
        this.subscriptionId = subscriptionId;
        this.memberId = memberId;
        this.planId = planId;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = SubscriptionStatus.ACTIVE;
    }

    public boolean isActive() {
        LocalDate today = LocalDate.now();
        if (status == SubscriptionStatus.ACTIVE && !today.isAfter(endDate)) {
            return true;
        }
        return false;
    }

    public void renew(int months) {
        this.endDate = this.endDate.plusMonths(months);
        this.status = SubscriptionStatus.ACTIVE;
    }

    public void freeze() {
        this.status = SubscriptionStatus.FROZEN;
    }

    public void unfreeze() {
        this.status = SubscriptionStatus.ACTIVE;
    }

    public void cancel() {
        this.status = SubscriptionStatus.CANCELLED;
    }

    public void markExpired() {
        this.status = SubscriptionStatus.EXPIRED;
    }

    public int getSubscriptionId() {
        return subscriptionId;
    }

    public int getMemberId() {
        return memberId;
    }

    public int getPlanId() {
        return planId;
    }

    public void setPlanId(int planId) {
        this.planId = planId;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    @Override
    public String toString() {
        return "Subscription #" + subscriptionId + " (Member " + memberId + ", Status: " + status + ", Ends: " + endDate + ")";
    }
}
