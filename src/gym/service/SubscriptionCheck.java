package gym.service;

import gym.model.Member;

/**
 * The one place where O's code asks "may this member book a class or enter the gym?"
 * (UC-03 «include» Verify Subscription, UC-04 precondition "active subscription").
 * Returns null when allowed, otherwise the reason shown to the user (Deny Entry).
 */
final class SubscriptionCheck {
    private SubscriptionCheck() { }

    static String whyNotAllowed(Member member) {
        if (!member.isActive()) return "the member account is inactive";
        // A's Subscription is not on master yet. docs/integration-O.md has the tested code that goes here
        // after the merge (no subscription / frozen / cancelled / expired on <endDate>).
        return null;
    }
}
