# Chennai Ride App (core Java 17, no libraries)

A console engine that simulates one working day of a bike / auto / cab ride-hailing app in Chennai.

## How to run

**Requirement:** JDK 17 or newer (`javac -version`). Nothing else - no Maven, no jars.

| Way | Steps |
|---|---|
| VS Code | Install the *Extension Pack for Java*, open this folder (`chennai-ride-app`), open `ChennaiRideApp.java` and click **Run**, or use *Run and Debug* and pick **Run ChennaiRideApp** / **Run SelfCheck** |
| Linux / macOS | `./build.sh` |
| Windows | `build.bat` |
| Manual | `javac --release 17 -encoding UTF-8 -d out $(find src -name "*.java")` then `java -cp out com.ridehailing.app.ChennaiRideApp` and `java -cp out com.ridehailing.check.SelfCheck` |

If the rupee sign shows as `?` on Windows, run `chcp 65001` first (build.bat does this).
Output is identical on every run (simulated clock + seeded `Random`). `output.txt` holds a saved run.

## Where each OOPs concept is used

| Concept | Where |
|---|---|
| Encapsulation | All fields `private`. `Ride` has **no** `setStatus()`; status changes only in `assignCaptain`, `markArrived`, `start`, `cancel`, `complete`, `markPaymentPending`, `captainWithdraws`. |
| Abstract classes | `User`, `Vehicle`, `Cab` |
| Interfaces | `Payable` (`UpiPayment`, `CashPayment`, `WalletPayment`), `Notifier` (`PushNotifier`, `SmsNotifier`) |
| Hierarchical inheritance | `User -> Customer / Captain`; `Vehicle -> Bike / Auto / Cab` |
| Multilevel inheritance | `Vehicle -> Cab -> CabEconomy / CabPremium` |
| Runtime polymorphism | `Vehicle.calculateBaseFare()` (final, written once) calls the overridden `baseFare()`, `perKmRate()`, `perMinuteRate()`, `minimumFare()`; `CabPremium` overrides `averageSpeedKmph()` |
| Dynamic dispatch | `PaymentService.collect(Payable, Money)` calls `payable.pay()` with no `instanceof`; `RideService.notifyUser` loops over `Notifier`s |
| Method overloading | `Money.of(long/String/BigDecimal)`, three `Captain` constructors chained with `this(...)`, `Vehicle` constructors, three `RideService.bookRide(...)` versions |
| Composition | `Captain` has a `final Vehicle` set once in the constructor |
| Aggregation | `Ride` refers to a `Customer` (through `RideRequest`) and a `Captain` |
| Immutability / value objects | `Money`, `Location`, `FareReceipt` (derives subtotal/GST/total from line items), `RideRequest`, `FareEstimate`, `OutstandingFee`, `TimelineEntry` |
| Enums with fields and methods | `VehicleType` (fees, `canCarry`), `RideStatus` (`isActive`, `canBeCancelled`), `CaptainStatus` (`canReceiveOffers`), `PaymentMethod`, `CancellationReason` (+ nested `Party`) |
| `static` members | ID counters (`Customer`, `Captain`, `Ride`), `FareReceipt.GST_PERCENT`, `EarningsService.COMMISSION_PERCENT`, `MatchingService.MATCH_RADIUS_KM`, `ChennaiPlaces` constants, static nested `EarningsService.DayEarnings` |
| `final` | `final` classes `Bike`, `Auto`, `CabEconomy`, `CabPremium`, `Money`, `Location`; `final` methods `calculateBaseFare`, `travelMinutes`, `User.equals/hashCode`, `User.moveTo`; `final` fields everywhere |
| `equals` / `hashCode` / `toString` | by id: `User`, `Ride`; by registration: `Vehicle`; by value: `Money`; by coordinates: `Location` |
| Custom exceptions | checked `RideHailingException` hierarchy in `exception/` |
| Narrowed checked exceptions | `WalletPayment.pay` throws only `InsufficientWalletBalanceException`; `UpiPayment.pay` and `CashPayment.pay` declare none |

## Checked vs unchecked exceptions (design decision)

* **Checked (`RideHailingException` and subclasses)** are *business outcomes that can legitimately happen* in a correct program: the captain is busy, the wallet is low, the booking is outside Chennai, the OTP is wrong. The caller must decide what to do (show a message, retry, refuse), so the compiler forces them to handle it.
* **Unchecked (`IllegalArgumentException`, `IllegalStateException`)** are *programming mistakes*: negative money, a `null` location, a Karnataka number plate, using a payment object twice. The caller cannot sensibly recover; a fix in the code is needed, so no `throws` clutter.

## Project layout

```
src/com/ridehailing/
  app/          ChennaiRideApp (main), ChennaiWorld (wiring + seed data)
  model/common/ Money, Location, ServiceArea, ChennaiPlaces
  model/user/   User, Customer, Captain, CaptainStatus
  model/vehicle/Vehicle, Bike, Auto, Cab, CabEconomy, CabPremium, VehicleType
  model/ride/   Ride, RideRequest, RideStatus, FareEstimate, FareReceipt, OutstandingFee, CancellationReason, TimelineEntry
  model/payment/Payable, UpiPayment, CashPayment, WalletPayment, PaymentMethod, PaymentStatus
  notification/ Notifier, PushNotifier, SmsNotifier, NotificationLog, RideEvent
  service/      RideService, MatchingService, FareService, PaymentService, EarningsService, RatingService, CaptainService, CustomerService
  time/         SimulatedClock
  exception/    RideHailingException + 10 subclasses
  check/        SelfCheck (46 checks)
```

## Design notes

* `bookRide` creates the ride in `REQUESTED` and locks the surge; `dispatchAndAssign` then runs matching. This keeps "open requests" (used for surge) meaningful.
* A captain who cancels after accepting is handled by `Ride.captainWithdraws`, which moves the ride back to `REQUESTED` and excludes that captain from re-matching.
* Fees from cancellations are stored as `OutstandingFee` on the customer and added to the next *successfully paid* ride; the money goes to the captain who lost time.
* `EarningsService.isBalanced()` checks `paid = captain earnings + commission + GST` and `paid = cash + digital`.
