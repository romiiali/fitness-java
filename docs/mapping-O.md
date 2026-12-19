# Design → Code mapping (O: Classes, Booking, Attendance)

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

Diagrams: docs/sequence/UC03_CheckIn.puml, docs/sequence/UC04_BookClass.puml, docs/state/Booking_State.puml,
docs/state/GymClass_State.puml, docs/class-diagram/O_Classes_Booking_Attendance.puml (O's part of the refined class diagram).

## OOP principles in this part
- **Encapsulation:** all fields are private. `GymClass.getBookings()` returns an unmodifiable list, so a booking can only be added through `addBooking()`, which checks that the class is active and has a free seat. `Room.addClass()` is package-private, so only `GymClass.setRoom()` can change the room link.
- **Inheritance:** `MyClassesPanel extends ClassesPanel` (the trainer screen reuses the admin screen with a trainer filter); `EntryDeniedException extends IllegalStateException`.
- **Polymorphism:** `Forms.run()` and `Forms.showForm()` catch `IllegalStateException`, so they also show an `EntryDeniedException` without knowing about it; `CheckInPanel` catches the subclass first to open the Deny Entry dialog. The combo boxes override `getListCellRendererComponent()` to show "Studio A (20 people, floor 1)".
- **Abstraction:** `/availableSeats` is derived (`maxCapacity − confirmed bookings`), so it can never be out of date. `SubscriptionCheck.whyNotAllowed()` hides how a subscription is checked from booking and check-in.
- **State machines in code:** each state diagram transition is a method; a transition that is not in the diagram (cancel twice, confirm a confirmed booking) throws `IllegalStateException`, and the UI shows the message.
- **Separation of layers:** panels call services only; services validate, change the models and call `DataStore.save()`.
