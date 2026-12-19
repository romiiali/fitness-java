# O's part: integration notes (for M and A)

## Screens for MainFrame (per role)
| Role | Tab | Panel |
|---|---|---|
| Admin | Classes | `new gym.ui.admin.ClassesPanel()` |
| Admin | Check-In | `new gym.ui.admin.CheckInPanel()` |
| Trainer | My Classes | `new gym.ui.trainer.MyClassesPanel(trainer)` |
| Member | Book Classes | `new gym.ui.member.ClassBookingPanel(member)` |

Each panel has a public `refresh()`; call it when its tab is selected so it shows changes made on other tabs.

Until MainFrame exists, run `gym.ui.ClassesPreview`: it opens all four screens with sample data
in a temporary file (it never touches data/gym.dat).

## DataStore
O added `getGymClasses()`, `getRooms()` and `getAttendances()`. The lists are created on first use,
so a gym.dat saved before they existed still loads (tested). Rooms: `ClassService.getRooms()`
creates Studio A (20), Studio B (15) and Spin Room (12) the first time.

## Subscription check (A)
`SubscriptionCheck.whyNotAllowed(member)` is the only place O's code asks about subscriptions.
On master it only checks `member.isActive()`, because A's `Subscription` is not on master yet.
After A's branch (`feature/sub-payment`) is merged, replace the method body with this; it uses A's
`SubscriptionService`, so check-in and booking follow the same "latest subscription" rule as A's screens
(tested on the merged code: no subscription, frozen, expired and cancelled are denied with the reason;
a valid subscription enters and can book):

```java
// add: import gym.model.Subscription;
static String whyNotAllowed(Member member) {
    if (!member.isActive()) return "the member account is inactive";
    Subscription s = new SubscriptionService(new PaymentService()).getLatestSubscriptionForMember(member.getMemberId());
    if (s == null) return "no subscription";
    if (s.isActive()) return null;
    return switch (s.getStatus()) {
        case FROZEN -> "the subscription is frozen";
        case CANCELLED -> "the subscription was cancelled";
        default -> "the subscription expired on " + s.getEndDate(); // EXPIRED, or ACTIVE with the end date passed
    };
}
```

Heads-up: A's new DataStore lists are `final` fields with `= new ArrayList<>()`. Java does not run field
initializers when it loads a saved object, so after the merge they are null if someone opens a gym.dat
saved before them. Delete data/gym.dat once after merging (or create the lists on first use, like O's getters).

## Tests run on this branch
- Compiles with `javac --release 17` together with everyone's code on master.
- 86 checks on the rules: room and trainer clashes, capacity, waiting list order, promotion on cancel
  and on bigger capacity, notifications, class cancel/complete, check-in/out, Deny Entry,
  save and reload in a new JVM, and loading an old gym.dat.
- Test merge with A's `feature/sub-payment` branch (latest push): no conflicts, compiles, and the subscription code above passes 7 checks.
