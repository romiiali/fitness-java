package gym.service;

import gym.data.DataStore;
import gym.model.Admin;
import gym.model.Member;
import gym.model.MembershipPlan;
import gym.model.User;
import gym.model.enums.Role;

import java.time.LocalDate;

/** Creates the first accounts, so we can log in when there is no saved data yet. */
public class DefaultData {
    private final DataStore store = DataStore.getInstance();

    public void createIfNeeded() {
        boolean firstRun = store.getUsers().isEmpty();
        if (!hasAdmin()) {
            createAdmin();
        }
        if (firstRun) {
            createTrainerAndMember();
        }
    }

    private boolean hasAdmin() {
        for (User user : store.getUsers()) {
            if (user.getRole() == Role.ADMIN) {
                return true;
            }
        }
        return false;
    }

    private void createAdmin() {
        Admin admin = new Admin(store.nextId(), "Gym Admin", "01000000000", "admin@gym.com", "Male",
                LocalDate.of(1990, 1, 1), LocalDate.now(), 10000, 8, 1);
        AccountService accounts = new AccountService();
        accounts.checkUsernameFree("admin");
        accounts.createAccount("admin", "admin123", Role.ADMIN, admin);
        store.save();
    }

    private void createTrainerAndMember() {
        TrainerService trainers = new TrainerService();
        trainers.add("Test Trainer", "01000000001", "trainer@gym.com", "Male", "1992-05-10",
                "8000", "8", "Fitness", "ACE", "5", "trainer", "trainer123");

        MemberService members = new MemberService();
        Member member = members.register("Test Member", "01000000002", "member@gym.com", "Female", "2003-03-15",
                "01000000003", "Get fit", "member", "member123");

        SubscriptionService subscriptions = new SubscriptionService(new PaymentService());
        MembershipPlan plan = subscriptions.createPlan("Monthly", 1, 500);
        subscriptions.assignSubscription(member, plan);
    }
}
