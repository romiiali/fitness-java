package gym.service;

import gym.data.DataStore;
import gym.model.Invoice;
import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.Notification;
import gym.model.Subscription;
import gym.model.enums.SubscriptionStatus;


import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

public class SubscriptionService {
    private DataStore dataStore;
    private PaymentService paymentService;
    private NotificationService notificationService;

    public SubscriptionService(PaymentService paymentService) {
        this.dataStore = DataStore.getInstance();
        this.paymentService = paymentService;
        this.notificationService = new NotificationService();
    }


    public MembershipPlan createPlan(String name, int durationMonths, double price) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Plan name cannot be empty.");
        }
        if (durationMonths <= 0) {
            throw new IllegalArgumentException("Duration must be at least 1 month.");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }

        int planId = dataStore.nextId();
        MembershipPlan plan = new MembershipPlan(planId, name.trim(), durationMonths, price);
        dataStore.getMembershipPlans().add(plan);
        dataStore.save();
        return plan;
    }

    public void updatePlan(int planId, String name, int durationMonths, double price) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Plan name cannot be empty.");
        }
        if (durationMonths <= 0) {
            throw new IllegalArgumentException("Duration must be at least 1 month.");
        }
        if (price <= 0) {
            throw new IllegalArgumentException("Price must be greater than zero.");
        }

        MembershipPlan plan = findPlanById(planId);
        if (plan == null) {
            throw new IllegalArgumentException("Plan not found.");
        }

        plan.setName(name.trim());
        plan.setDurationMonths(durationMonths);
        plan.setPrice(price);
        dataStore.save();
    }

    public List<MembershipPlan> getAllPlans() {
        return dataStore.getMembershipPlans();
    }

    public MembershipPlan findPlanById(int planId) {
        List<MembershipPlan> plans = dataStore.getMembershipPlans();
        for (int i = 0; i < plans.size(); i++) {
            MembershipPlan p = plans.get(i);
            if (p.getPlanId() == planId) {
                return p;
            }
        }
        return null;
    }


    public Subscription assignSubscription(Member member, MembershipPlan plan) {
        if (member == null || plan == null) {
            throw new IllegalArgumentException("Member and plan are required.");
        }

        Subscription existing = getLatestSubscriptionForMember(member.getMemberId());
        if (existing != null) {
            if (existing.isActive() || existing.getStatus() == SubscriptionStatus.FROZEN) {
                throw new IllegalStateException("Member already has an active or frozen subscription.");
            }
        }

        int subId = dataStore.nextId();
        LocalDate startDate = LocalDate.now();
        LocalDate endDate = startDate.plusMonths(plan.getDurationMonths());

        Subscription subscription = new Subscription(subId, member.getMemberId(), plan.getPlanId(), startDate, endDate);
        dataStore.getSubscriptions().add(subscription);

        paymentService.createInvoice(member.getMemberId(), subId, plan.getPrice());
        notificationService.send(member, "Subscription assigned: " + plan.getName() + " until " + endDate + ". Payment due: " + plan.getPrice());

        dataStore.save();
        return subscription;
    }

    public Invoice renewSubscription(Subscription subscription, MembershipPlan plan) {
        if (subscription == null || plan == null) {
            throw new IllegalArgumentException("Subscription and plan are required.");
        }
        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new IllegalStateException("Cannot renew a cancelled subscription.");
        }
        if (subscription.getStatus() == SubscriptionStatus.FROZEN) {
            throw new IllegalStateException("Cannot renew a frozen subscription. Unfreeze it first.");
        }

        subscription.setPlanId(plan.getPlanId());
        subscription.renew(plan.getDurationMonths());

        Invoice invoice = paymentService.createInvoice(subscription.getMemberId(), subscription.getSubscriptionId(), plan.getPrice());

        Member member = findMemberById(subscription.getMemberId());
        if (member != null) {
            notificationService.send(member, "Subscription renewed until " + subscription.getEndDate()
                    + ". Payment due: " + plan.getPrice());
        }

        dataStore.save();
        return invoice;
    }

    public void freezeSubscription(Subscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("Subscription is required.");
        }
        if (subscription.getStatus() != SubscriptionStatus.ACTIVE) {
            throw new IllegalStateException("Only an active subscription can be frozen.");
        }
        subscription.freeze();
        dataStore.save();
    }

    public void unfreezeSubscription(Subscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("Subscription is required.");
        }
        if (subscription.getStatus() != SubscriptionStatus.FROZEN) {
            throw new IllegalStateException("Only a frozen subscription can be unfrozen.");
        }
        subscription.unfreeze();
        dataStore.save();
    }

    public void cancelSubscription(Subscription subscription) {
        if (subscription == null) {
            throw new IllegalArgumentException("Subscription is required.");
        }
        if (subscription.getStatus() == SubscriptionStatus.CANCELLED) {
            throw new IllegalStateException("Subscription is already cancelled.");
        }
        subscription.cancel();
        dataStore.save();
    }

    public List<Subscription> getSubscriptionsForMember(int memberId) {
        List<Subscription> result = new ArrayList<>();
        List<Subscription> allSubs = dataStore.getSubscriptions();
        for (int i = 0; i < allSubs.size(); i++) {
            Subscription sub = allSubs.get(i);
            if (sub.getMemberId() == memberId) {
                result.add(sub);
            }
        }
        return result;
    }

    public Subscription getLatestSubscriptionForMember(int memberId) {
        List<Subscription> memberSubs = getSubscriptionsForMember(memberId);
        if (memberSubs.size() == 0) {
            return null;
        }
        return memberSubs.get(memberSubs.size() - 1);
    }


    public List<Member> getAllMembers() {
        return dataStore.getMembers();
    }

    public Member findMemberById(int memberId) {
        List<Member> members = dataStore.getMembers();
        for (int i = 0; i < members.size(); i++) {
            Member m = members.get(i);
            if (m.getMemberId() == memberId) {
                return m;
            }
        }
        return null;
    }


    public int sendExpiryReminders() {
        LocalDate today = LocalDate.now();
        LocalDate sevenDaysLater = today.plusDays(7);
        List<Subscription> allSubs = dataStore.getSubscriptions();
        int remindersSent = 0;
        boolean changed = false;

        for (int i = 0; i < allSubs.size(); i++) {
            Subscription sub = allSubs.get(i);
            if (sub.getStatus() != SubscriptionStatus.ACTIVE) {
                continue;
            }

            LocalDate endDate = sub.getEndDate();
            if (today.isAfter(endDate)) {
                sub.markExpired();
                changed = true;
            } else if (!endDate.isAfter(sevenDaysLater)) {
                Member member = findMemberById(sub.getMemberId());
                if (member != null) {
                    long daysLeft = ChronoUnit.DAYS.between(today, endDate);
                    String message;
                    if (daysLeft == 0) {
                        message = "Reminder: Your subscription expires today (" + endDate + ").";
                    } else {
                        message = "Reminder: Your subscription expires in " + daysLeft + " day(s) on " + endDate + ".";
                    }
                    if (!alreadySent(member, message)) {
                        notificationService.send(member, message);
                        remindersSent = remindersSent + 1;
                        changed = true;
                    }
                }
            }
        }

        if (changed) {
            dataStore.save();
        }
        return remindersSent;
    }

    /** So opening the app twice on the same day does not send the same reminder twice. */
    private boolean alreadySent(Member member, String message) {
        for (Notification n : member.getNotifications()) {
            if (n.getMessage().equals(message)) {
                return true;
            }
        }
        return false;
    }

}
