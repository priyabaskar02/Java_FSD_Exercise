package com.ridehailing.service;

import com.ridehailing.model.common.Money;
import com.ridehailing.model.payment.PaymentMethod;
import com.ridehailing.model.ride.FareReceipt;
import com.ridehailing.model.ride.OutstandingFee;
import com.ridehailing.model.ride.Ride;
import com.ridehailing.model.user.Captain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Splits every paid ride between captains, platform and government, and checks the books balance. */
public class EarningsService {
    public static final int COMMISSION_PERCENT = 20;

    /** Per-captain, per-day record. */
    public static class DayEarnings {
        private final Captain captain;
        private final LocalDate date;
        private int rides;
        private Money earnings = Money.ZERO;
        private Money cashCollected = Money.ZERO;
        private Money digitalCollected = Money.ZERO;

        private DayEarnings(Captain captain, LocalDate date) {
            this.captain = captain;
            this.date = date;
        }

        public Captain getCaptain() { return captain; }
        public LocalDate getDate() { return date; }
        public int getRides() { return rides; }
        public Money getEarnings() { return earnings; }
        public Money getCashCollected() { return cashCollected; }
        public Money getDigitalCollected() { return digitalCollected; }
    }

    private final Map<LocalDate, Map<String, DayEarnings>> byDay = new TreeMap<>();
    private Money totalPaid = Money.ZERO;
    private Money commission = Money.ZERO;
    private Money gst = Money.ZERO;
    private Money cashCollected = Money.ZERO;
    private Money digitalCollected = Money.ZERO;

    public void recordPayment(Ride ride, PaymentMethod method, LocalDateTime at) {
        recordPayment(ride.getCaptain(), ride.getReceipt(), ride.getAppliedFees(), method, at);
    }

    public void recordPayment(Captain rideCaptain, FareReceipt receipt, List<OutstandingFee> fees,
                              PaymentMethod method, LocalDateTime at) {
        Money rideAmount = receipt.rideAmount();
        Money rideCommission = rideAmount.percent(COMMISSION_PERCENT);
        Money rideShare = rideAmount.minus(rideCommission);

        DayEarnings rideDay = day(rideCaptain, at);
        rideDay.rides++;
        rideDay.earnings = rideDay.earnings.plus(rideShare);
        commission = commission.plus(rideCommission);
        gst = gst.plus(receipt.gst());

        Money ownedByRideCaptain = rideShare;
        for (OutstandingFee fee : fees) { // old fees belong to the captain who lost their time
            Money feeCommission = fee.getAmount().percent(COMMISSION_PERCENT);
            Money feeShare = fee.getAmount().minus(feeCommission);
            DayEarnings feeDay = day(fee.getCaptain(), at);
            feeDay.earnings = feeDay.earnings.plus(feeShare);
            commission = commission.plus(feeCommission);
            if (fee.getCaptain().equals(rideCaptain)) {
                ownedByRideCaptain = ownedByRideCaptain.plus(feeShare);
            }
        }

        Money total = receipt.total();
        totalPaid = totalPaid.plus(total);
        if (method == PaymentMethod.CASH) {
            cashCollected = cashCollected.plus(total);
            rideDay.cashCollected = rideDay.cashCollected.plus(total);
            // the captain holds the cash and owes the platform everything that is not theirs
            rideCaptain.addDues(total.minus(ownedByRideCaptain));
        } else {
            digitalCollected = digitalCollected.plus(total);
            rideDay.digitalCollected = rideDay.digitalCollected.plus(total);
        }
    }

    public Money totalCaptainEarnings() {
        Money sum = Money.ZERO;
        for (Map<String, DayEarnings> day : byDay.values()) {
            for (DayEarnings d : day.values()) {
                sum = sum.plus(d.earnings);
            }
        }
        return sum;
    }

    public boolean isBalanced() {
        Money split = totalCaptainEarnings().plus(commission).plus(gst);
        return totalPaid.equals(split) && totalPaid.equals(cashCollected.plus(digitalCollected));
    }

    public Money getTotalPaid() { return totalPaid; }
    public Money getCommission() { return commission; }
    public Money getGst() { return gst; }
    public Money getCashCollected() { return cashCollected; }
    public Money getDigitalCollected() { return digitalCollected; }

    public DayEarnings earningsOf(Captain captain, LocalDate date) {
        Map<String, DayEarnings> day = byDay.get(date);
        return day == null ? null : day.get(captain.getId());
    }

    public String report() {
        StringBuilder sb = new StringBuilder();
        for (Map.Entry<LocalDate, Map<String, DayEarnings>> day : byDay.entrySet()) {
            sb.append("  Date ").append(day.getKey()).append('\n');
            sb.append(String.format("  %-9s %-10s %5s %12s %12s %12s %12s%n", "Captain", "Name", "Rides",
                    "Earnings", "Cash held", "Digital", "Dues owed"));
            for (DayEarnings d : day.getValue().values()) {
                sb.append(String.format("  %-9s %-10s %5d %12s %12s %12s %12s%n", d.captain.getId(),
                        d.captain.getName(), d.rides, d.earnings, d.cashCollected, d.digitalCollected,
                        d.captain.getDuesOwed()));
            }
        }
        sb.append('\n');
        sb.append("  Paid by customers ........ ").append(totalPaid).append('\n');
        sb.append("  Captain earnings ......... ").append(totalCaptainEarnings()).append('\n');
        sb.append("  Platform commission ...... ").append(commission).append('\n');
        sb.append("  GST (government) ......... ").append(gst).append('\n');
        sb.append("  Cash collected ........... ").append(cashCollected).append('\n');
        sb.append("  Digital collected ........ ").append(digitalCollected).append('\n');
        sb.append("  Books balanced: ").append(isBalanced() ? "YES" : "NO");
        return sb.toString();
    }

    private DayEarnings day(Captain captain, LocalDateTime at) {
        LocalDate date = at.toLocalDate();
        Map<String, DayEarnings> day = byDay.computeIfAbsent(date, d -> new LinkedHashMap<>());
        return day.computeIfAbsent(captain.getId(), id -> new DayEarnings(captain, date));
    }
}
