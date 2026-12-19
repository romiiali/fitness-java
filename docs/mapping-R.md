# Design → Code mapping (R: Members, Trainers, Workout Plans)

| Design element                                     | Java class / method                                                | File                                            |
| -------------------------------------------------- | ------------------------------------------------------------------ | ----------------------------------------------- |
| Person (abstract)                                  | `Person`, `updateProfile()`                                        | src/gym/model/Person.java                       |
| Staff (abstract)                                   | `Staff`                                                            | src/gym/model/Staff.java                        |
| Member                                             | `Member` (`deactivate()`, `assignTrainer()`, `viewWorkoutPlans()`) | src/gym/model/Member.java                       |
| Member.status                                      | `MemberStatus` enum (ACTIVE, INACTIVE)                             | src/gym/model/enums/MemberStatus.java           |
| Trainer                                            | `Trainer`                                                          | src/gym/model/Trainer.java                      |
| WorkoutPlan ◆— Exercise (composition)              | `WorkoutPlan.addExercise()/removeExercise()`, `Exercise`           | src/gym/model/WorkoutPlan.java, Exercise.java   |
| UC-01 Register Member                              | `MemberService.register()`                                         | src/gym/service/MemberService.java              |
| UC-01 «include» Validate Data and Check Duplicates | `Validator.*`, `MemberService.checkNoDuplicate()`                  | src/gym/util/Validator.java, MemberService.java |
| UC-01 «include» Generate Member ID                 | `DataStore.nextId()`                                               | src/gym/data/DataStore.java                     |
| Admin.searchMember()                               | `MemberService.search()`                                           | src/gym/service/MemberService.java              |
| Admin.deactivateMember()                           | `MemberService.deactivate()`                                       | src/gym/service/MemberService.java              |
| Admin.assignTrainer()                              | `MemberService.assignTrainer()`                                    | src/gym/service/MemberService.java              |
| Admin.manageTrainers()                             | `TrainerService.add()/update()/remove()`                           | src/gym/service/TrainerService.java             |
| Trainer.viewAssignedMembers()                      | `TrainerService.getAssignedMembers()`                              | src/gym/service/TrainerService.java             |
| UC-05 Create Workout Plan                          | `WorkoutPlanService.create()`                                      | src/gym/service/WorkoutPlanService.java         |
| UC-05 «include» Add Exercises                      | `WorkoutPlanService.buildExercise()`                               | src/gym/service/WorkoutPlanService.java         |
| UC-05 «include» Send Notification                  | `NotificationService.send()`                                       | src/gym/service/NotificationService.java        |
| Trainer.updateWorkoutPlan()                        | `WorkoutPlanService.update()`                                      | src/gym/service/WorkoutPlanService.java         |
| UC-05 View Workout Plan (Member)                   | `MyWorkoutPlansPanel`                                              | src/gym/ui/member/MyWorkoutPlansPanel.java      |
| UI: Admin members                                  | `MembersPanel`                                                     | src/gym/ui/admin/MembersPanel.java              |
| UI: Admin trainers                                 | `TrainersPanel`                                                    | src/gym/ui/admin/TrainersPanel.java             |
| UI: Trainer plans / members                        | `WorkoutPlansPanel`, `AssignedMembersPanel`                        | src/gym/ui/trainer/                             |
| UI: Member profile                                 | `ProfilePanel`                                                     | src/gym/ui/member/ProfilePanel.java             |

## OOP principles in this part

- **Encapsulation:** all fields are private; `Member.viewWorkoutPlans()` returns an unmodifiable list, so plans can only be added through `WorkoutPlan`.
- **Inheritance:** `Person → Member`, `Person → Staff → Trainer`.
- **Abstraction:** `Person` and `Staff` are abstract and can't be created on their own.
- **Composition:** a `WorkoutPlan` owns its `Exercise` objects; deleting the plan deletes them.
- **Separation of layers:** UI panels call services only; services validate and then use `DataStore`.



| Diagram element                         | Java class/method                                                                               | File                                          |
| --------------------------------------- | ----------------------------------------------------------------------------------------------- | --------------------------------------------- |
| MembershipPlan (Class)                  | `MembershipPlan`                                                                                | `src/gym/model/MembershipPlan.java`           |
| Subscription (Class)                    | `Subscription` (`isActive()`, `renew()`, `freeze()`, `unfreeze()`, `cancel()`, `markExpired()`) | `src/gym/model/Subscription.java`             |
| Invoice (Class)                         | `Invoice` (`addPayment()`, `getTotalPaid()`, `getBalance()`, `updateStatus()`)                  | `src/gym/model/Invoice.java`                  |
| Payment (Class)                         | `Payment`                                                                                       | `src/gym/model/Payment.java`                  |
| SubscriptionStatus (Enum)               | `SubscriptionStatus`                                                                            | `src/gym/model/enums/SubscriptionStatus.java` |
| PaymentMethod (Enum)                    | `PaymentMethod`                                                                                 | `src/gym/model/enums/PaymentMethod.java`      |
| InvoiceStatus (Enum)                    | `InvoiceStatus`                                                                                 | `src/gym/model/enums/InvoiceStatus.java`      |
| Manage Plans (Admin)                    | `SubscriptionService.createPlan()`, `updatePlan()`                                              | `src/gym/service/SubscriptionService.java`    |
| Manage Plans UI                         | `PlanManagementPanel`                                                                           | `src/gym/ui/admin/PlanManagementPanel.java`   |
| Assign Subscription                     | `SubscriptionService.assignSubscription()`                                                      | `src/gym/service/SubscriptionService.java`    |
| Renew Subscription (UC-02)              | `SubscriptionService.renewSubscription()`                                                       | `src/gym/service/SubscriptionService.java`    |
| Freeze / Unfreeze / Cancel Subscription | `SubscriptionService.freezeSubscription()`, `unfreezeSubscription()`, `cancelSubscription()`    | `src/gym/service/SubscriptionService.java`    |
| Expiry Reminders (7 days)               | `SubscriptionService.sendExpiryReminders()`                                                     | `src/gym/service/SubscriptionService.java`    |
| Create Invoice & Record Payment         | `PaymentService.createInvoice()`, `recordPayment()`, `getOutstandingBalance()`                  | `src/gym/service/PaymentService.java`         |
| Print Receipt                           | `PaymentService.buildReceiptText()`                                                             | `src/gym/service/PaymentService.java`         |
| Admin Payments & Subscriptions UI       | `AdminPaymentsPanel`                                                                            | `src/gym/ui/admin/AdminPaymentsPanel.java`    |
| Member Payments & Balance UI            | `MemberPaymentsPanel`                                                                           | `src/gym/ui/member/MemberPaymentsPanel.java`  |

**OOP Principles — in this part**

- **Encapsulation:** In `MembershipPlan`, `Subscription`, `Invoice`, and `Payment`, all fields are declared `private` with controlled access via getters/setters and domain methods. For example, `Invoice.getPayments()` returns `Collections.unmodifiableList(payments)` so new payments can only be added through `Invoice.addPayment()`, which automatically updates the invoice status.

- **Composition:** `Invoice` owns its `List<Payment>` collection internally and computes totals and status (`getTotalPaid()`, `getBalance()`, `updateStatus()`) directly from its owned payments.

- **Inheritance & Polymorphism (Overriding):** All three UI panels (`PlanManagementPanel`, `AdminPaymentsPanel`, `MemberPaymentsPanel`) extend `javax.swing.JPanel`, and models override `toString()` to provide readable display text (e.g., `MembershipPlan.toString()` in combo boxes). Each panel also overrides `DefaultTableModel.isCellEditable()` to keep tables read-only.
