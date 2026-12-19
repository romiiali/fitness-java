# Design to code mapping

Diagrams: `docs/class-diagram`, `docs/sequence`, `docs/state`.

## M: Core, login, notifications, equipment (Mohamed)
| Design element | Java class / method | File |
|---|---|---|
| Person, Staff (abstract) | `Person`, `Staff` | src/gym/model/Person.java, Staff.java |
| Admin | `Admin extends Staff` | src/gym/model/Admin.java |
| User | `User` (username, passwordHash, role, person) | src/gym/model/User.java |
| Role | `Role` enum (ADMIN, TRAINER, MEMBER) | src/gym/model/enums/Role.java |
| User.login() | `AuthService.login()` | src/gym/service/AuthService.java |
| User.logout() | `MainFrame.logout()` | src/gym/ui/MainFrame.java |
| Role-based access | `Person.getDashboardTabs()`, overridden in `Admin`, `Trainer`, `Member` | src/gym/model/ |
| Passwords stored hashed | `PasswordHasher.hash()` (SHA-256) | src/gym/util/PasswordHasher.java |
| First accounts | `DefaultData.createIfNeeded()` | src/gym/service/DefaultData.java |
| Notification | `Notification` | src/gym/model/Notification.java |
| Notification.send() | `NotificationService.send()` | src/gym/service/NotificationService.java |
| Equipment | `Equipment` (`logMaintenance()`, `finishMaintenance()`, `retire()`) | src/gym/model/Equipment.java |
| Equipment.updateCondition() | done by the three methods above, so only valid changes are possible | src/gym/model/Equipment.java |
| Equipment.condition | `EquipmentStatus` enum | src/gym/model/enums/EquipmentStatus.java |
| Equipment ◆— MaintenanceRecord (composition) | `Equipment.records`, `MaintenanceRecord` | src/gym/model/Equipment.java, MaintenanceRecord.java |
| MaintenanceRecord.updateStatus() | `MaintenanceRecord.finish()` (OPEN to DONE) | src/gym/model/MaintenanceRecord.java |
| Admin.manageEquipment() | `EquipmentService` | src/gym/service/EquipmentService.java |
| Saved data and backup | `DataStore.save()`, `load()` (Singleton) | src/gym/data/DataStore.java |
| UI: login and main window | `LoginFrame`, `MainFrame` | src/gym/ui/ |
| UI: Admin equipment | `EquipmentPanel` | src/gym/ui/admin/EquipmentPanel.java |
| UI: Member notifications | `NotificationsPanel` | src/gym/ui/member/NotificationsPanel.java |

## R: Members, trainers, workout plans (Rahma)
| Design element | Java class / method | File |
|---|---|---|
| Person (abstract) | `Person`, `updateProfile()` | src/gym/model/Person.java |
| Staff (abstract) | `Staff` | src/gym/model/Staff.java |
| Member | `Member` (`deactivate()`, `assignTrainer()`, `viewWorkoutPlans()`) | src/gym/model/Member.java |
| Member.status | `MemberStatus` enum (ACTIVE, INACTIVE) | src/gym/model/enums/MemberStatus.java |
| Trainer | `Trainer` | src/gym/model/Trainer.java |
| WorkoutPlan ◆— Exercise (composition) | `WorkoutPlan.addExercise()/removeExercise()`, `Exercise` | src/gym/model/WorkoutPlan.java, Exercise.java |
| UC-01 Register Member | `MemberService.register()` | src/gym/service/MemberService.java |
| UC-01 «include» Validate Data and Check Duplicates | `Validator.*`, `MemberService.checkNoDuplicate()` | src/gym/util/Validator.java, src/gym/service/MemberService.java |
| UC-01 «include» Generate Member ID | `DataStore.nextId()` | src/gym/data/DataStore.java |
| Admin.searchMember() | `MemberService.search()` | src/gym/service/MemberService.java |
| Admin.deactivateMember() | `MemberService.deactivate()` | src/gym/service/MemberService.java |
| Admin.assignTrainer() | `MemberService.assignTrainer()` | src/gym/service/MemberService.java |
| Admin.manageTrainers() | `TrainerService.add()/update()/remove()` | src/gym/service/TrainerService.java |
| Trainer.viewAssignedMembers() | `TrainerService.getAssignedMembers()` | src/gym/service/TrainerService.java |
| UC-05 Create Workout Plan | `WorkoutPlanService.create()` | src/gym/service/WorkoutPlanService.java |
| UC-05 «include» Add Exercises | `WorkoutPlanService.buildExercise()` | src/gym/service/WorkoutPlanService.java |
| UC-05 «include» Send Notification | `NotificationService.send()` | src/gym/service/NotificationService.java |
| Trainer.updateWorkoutPlan() | `WorkoutPlanService.update()` | src/gym/service/WorkoutPlanService.java |
| UC-05 View Workout Plan (Member) | `MyWorkoutPlansPanel` | src/gym/ui/member/MyWorkoutPlansPanel.java |
| UI: Admin members | `MembersPanel` | src/gym/ui/admin/MembersPanel.java |
| UI: Admin trainers | `TrainersPanel` | src/gym/ui/admin/TrainersPanel.java |
| UI: Trainer plans / members | `WorkoutPlansPanel`, `AssignedMembersPanel` | src/gym/ui/trainer/ |
| UI: Member profile | `ProfilePanel` | src/gym/ui/member/ProfilePanel.java |

## A: Membership plans, subscriptions, payments (Amr)
TODO (Amr): add the rows for MembershipPlan, Subscription, Invoice, Payment and UC-02.

## O: Classes, booking, attendance (Omar)
| Design element | Java class / method | File |
|---|---|---|
| GymClass | `GymClass` (`isFull()`, `getWaitlist()`, `addBooking()`, `cancel()`, `complete()`) | src/gym/model/GymClass.java |
| GymClass /availableSeats (derived) | `GymClass.getAvailableSeats()` (calculated, not stored) | src/gym/model/GymClass.java |
| GymClass.status | `ClassStatus` enum (SCHEDULED, FULL, CANCELLED, COMPLETED) | src/gym/model/enums/ClassStatus.java |
| Schedule.overlaps() | `Schedule.overlaps()` (same day and the times cross) | src/gym/model/Schedule.java |
| Room.checkAvailability() | `Room.checkAvailability(slot)`, `checkAvailability(slot, skip)` | src/gym/model/Room.java |
| Booking | `Booking` (`confirm()`, `cancel()`, `isActive()`) | src/gym/model/Booking.java |
| Booking.status | `BookingStatus` enum (CONFIRMED, WAITLISTED, CANCELLED) | src/gym/model/enums/BookingStatus.java |
| Attendance | `Attendance` (`recordCheckIn()`, `recordCheckOut()`, `isOpen()`) | src/gym/model/Attendance.java |
| GymClass 1 — 1..* Schedule (runs at) | `GymClass.getSchedule()/setSchedule()/addSchedule()` | src/gym/model/GymClass.java |
| GymClass 0..* — 1 Room (takes place in) | `GymClass.setRoom()` + `Room.addClass()/removeClass()` keep both sides in sync | src/gym/model/GymClass.java, Room.java |
| Booking 0..* — 1 GymClass (is for) | `Booking.getGymClass()`, `GymClass.getBookings()` | src/gym/model/Booking.java, GymClass.java |
| Member 1 — 0..* Booking (makes) | `Booking.getMember()`, `BookingService.getBookingsOf()` | src/gym/model/Booking.java, src/gym/service/BookingService.java |
| Member 1 — 0..* Attendance (has) | `Attendance.getMember()`, `CheckInService.getHistoryOf()` | src/gym/model/Attendance.java, src/gym/service/CheckInService.java |
| Trainer 1 — 0..* GymClass (leads) | `GymClass.getTrainer()`, `ClassService.getByTrainer()` | src/gym/model/GymClass.java, src/gym/service/ClassService.java |
| Staff.scheduleClass() (Admin or Trainer) | `ClassService.create()/update()` (room clash, trainer clash, capacity ≤ room capacity) | src/gym/service/ClassService.java |
| Cancel / complete a class | `ClassService.cancel()` (cancels its bookings, notifies), `ClassService.complete()` | src/gym/service/ClassService.java |
| UC-04 Book Class | `BookingService.book()` | src/gym/service/BookingService.java |
| UC-04 «include» View Class Schedule | `ClassService.getBookable()`, schedule table in `ClassBookingPanel` | src/gym/service/ClassService.java, src/gym/ui/member/ClassBookingPanel.java |
| UC-04 «include» Check Class Capacity | `GymClass.isFull()` | src/gym/model/GymClass.java |
| UC-04 «extend» Join Waiting List | `BookingService.book()` makes a WAITLISTED booking; `waitlistPosition()` | src/gym/service/BookingService.java |
| UC-04 «include» Send Notification | `NotificationService.send()` (M), called by `BookingService` and `ClassService` | src/gym/service/NotificationService.java |
| UC-04 precondition "active subscription" | `SubscriptionCheck.whyNotAllowed()` | src/gym/service/SubscriptionCheck.java |
| Member.cancelBooking() | `BookingService.cancel()`; the first waitlisted booking gets the seat (`fillFreeSeats()`) | src/gym/service/BookingService.java |
| UC-03 Check In Member / Admin.checkInMember() | `CheckInService.checkIn()` | src/gym/service/CheckInService.java |
| UC-03 «include» Verify Subscription | `SubscriptionCheck.whyNotAllowed()` | src/gym/service/SubscriptionCheck.java |
| UC-03 «include» Record Check-In Time | `Attendance.recordCheckIn()` | src/gym/model/Attendance.java |
| UC-03 «extend» Deny Entry | `EntryDeniedException` (the reason), "Deny Entry" dialog in `CheckInPanel` | src/gym/service/EntryDeniedException.java, src/gym/ui/admin/CheckInPanel.java |
| Check-out and attendance history | `CheckInService.checkOut()`, `getHistory()` | src/gym/service/CheckInService.java |
| Booking state diagram | `Booking.confirm()/cancel()`; invalid changes throw `IllegalStateException` | src/gym/model/Booking.java |
| GymClass state diagram | `GymClass.updateFullStatus()/cancel()/complete()` | src/gym/model/GymClass.java |
| UI: Admin classes | `ClassesPanel` (New Class, Edit, View Bookings, Cancel Class, Mark Completed) | src/gym/ui/admin/ClassesPanel.java |
| UI: Trainer classes | `MyClassesPanel extends ClassesPanel` (only the trainer's classes) | src/gym/ui/trainer/MyClassesPanel.java |
| UI: Member booking | `ClassBookingPanel` (schedule + Book, My Bookings + Cancel) | src/gym/ui/member/ClassBookingPanel.java |
| UI: Front-desk check-in | `CheckInPanel` (Check In, Check Out, history) | src/gym/ui/admin/CheckInPanel.java |
| Data | `DataStore.getGymClasses()/getRooms()/getAttendances()` | src/gym/data/DataStore.java |
