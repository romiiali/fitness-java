package gym.service;

import gym.model.Member;
import gym.model.Subscription;
import gym.model.enums.SubscriptionStatus;

/**
 * The one place that answers "may this member book a class or enter the gym?"
 * (UC-03 «include» Verify Subscription, UC-04 precondition "active subscription").
 * Returns null when allowed, otherwise the reason shown to the user (Deny Entry).
 */
final class SubscriptionCheck {
    private SubscriptionCheck() { }

    static String whyNotAllowed(Member member) {
        if (!member.isActive()) return "the member account is inactive";

        SubscriptionService service = new SubscriptionService(new PaymentService());
        Subscription s = service.getLatestSubscriptionForMember(member.getMemberId());
        if (s == null) return "no subscription";
        if (s.isActive()) return null;
        if (s.getStatus() == SubscriptionStatus.FROZEN) return "the subscription is frozen";
        if (s.getStatus() == SubscriptionStatus.CANCELLED) return "the subscription was cancelled";
        return "the subscription expired on " + s.getEndDate();
    }
}
