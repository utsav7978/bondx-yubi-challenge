package com.bondx.engine;

import com.bondx.domain.*;
import java.math.*;
import java.time.*;
import java.util.*;

public final class CashFlowScheduleGenerator {
    private CashFlowScheduleGenerator() { }

    public static CashFlowSchedule generate(Bond bond, LocalDate valuationDate, Set<LocalDate> holidays) {
        if (valuationDate == null || holidays == null) throw new IllegalArgumentException("Valuation date and holidays are required");
        List<LocalDate> dates = contractualDates(bond);
        List<CashFlow> flows = new ArrayList<>();
        LocalDate previous = null, next = null;
        for (int i = 1; i < dates.size(); i++) {
            LocalDate periodStart = dates.get(i - 1), contractual = dates.get(i);
            LocalDate payment = adjust(contractual, bond.businessDayConvention(), holidays);
            if (payment.isAfter(valuationDate)) {
                BigDecimal yf = DayCountCalculator.yearFraction(periodStart, contractual, bond.dayCount());
                BigDecimal coupon = bond.faceValue().multiply(bond.couponRate()).multiply(yf)
                        .setScale(10, RoundingMode.HALF_EVEN);
                BigDecimal principal = contractual.equals(bond.maturityDate()) ? bond.faceValue() : BigDecimal.ZERO;
                flows.add(new CashFlow(payment, coupon, principal));
                if (previous == null) previous = periodStart;
                if (next == null) next = payment;
            } else {
                previous = payment;
            }
        }
        return new CashFlowSchedule(flows, previous, next);
    }

    /** Returns the unadjusted contractual coupon boundaries, including issue and maturity. */
    static List<LocalDate> contractualDates(Bond bond) {
        TreeSet<LocalDate> dates = new TreeSet<>();
        dates.add(bond.issueDate());
        dates.add(bond.maturityDate());
        if (bond.firstCouponDate() != null) dates.add(bond.firstCouponDate());
        if (bond.lastCouponDate() != null) dates.add(bond.lastCouponDate());

        int months = bond.frequency().months();
        if (bond.lastCouponDate() != null || bond.firstCouponDate() == null) {
            // A supplied last coupon date anchors the regular periods backwards; otherwise maturity does.
            LocalDate anchor = bond.lastCouponDate() != null ? bond.lastCouponDate() : bond.maturityDate();
            LocalDate candidate = anchor.minusMonths(months);
            while (candidate.isAfter(bond.issueDate())
                    && (bond.firstCouponDate() == null || candidate.isAfter(bond.firstCouponDate()))) {
                dates.add(candidate);
                candidate = candidate.minusMonths(months);
            }
        } else {
            // A first coupon date without a last coupon date anchors regular periods forwards.
            LocalDate candidate = bond.firstCouponDate().plusMonths(months);
            while (candidate.isBefore(bond.maturityDate())) {
                dates.add(candidate);
                candidate = candidate.plusMonths(months);
            }
        }
        return List.copyOf(dates);
    }

    static LocalDate adjust(LocalDate date, BusinessDayConvention convention, Set<LocalDate> holidays) {
        if (isBusiness(date, holidays)) return date;
        if (convention == BusinessDayConvention.PRECEDING) {
            LocalDate x = date;
            do { x = x.minusDays(1); } while (!isBusiness(x, holidays));
            return x;
        }
        LocalDate x = date;
        do { x = x.plusDays(1); } while (!isBusiness(x, holidays));
        if (convention == BusinessDayConvention.MODIFIED_FOLLOWING && x.getMonth() != date.getMonth()) {
            x = date;
            do { x = x.minusDays(1); } while (!isBusiness(x, holidays));
        }
        return x;
    }

    private static boolean isBusiness(LocalDate d, Set<LocalDate> h) {
        return d.getDayOfWeek() != DayOfWeek.SATURDAY && d.getDayOfWeek() != DayOfWeek.SUNDAY && !h.contains(d);
    }
}
