package com.bondx.engine;

import com.bondx.domain.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class CashFlowScheduleGeneratorTest {
    private Bond sample() {
        return new Bond(UUID.fromString("00000000-0000-0000-0000-000000000002"), "Test Bond",
                new BigDecimal("1000"), new BigDecimal("0.06"), LocalDate.of(2024, 1, 1),
                LocalDate.of(2026, 1, 1), PaymentFrequency.SEMI_ANNUAL, "INR",
                DayCountConvention.ACT_365_FIXED, BusinessDayConvention.FOLLOWING);
    }

    @Test void createsFourSemiAnnualCouponsAndMaturityPrincipal() {
        CashFlowSchedule schedule = CashFlowScheduleGenerator.generate(sample(), LocalDate.of(2024, 1, 1), Set.of());
        assertEquals(4, schedule.cashFlows().size());
        assertEquals(LocalDate.of(2026, 1, 1), schedule.cashFlows().get(3).paymentDate());
        assertEquals(new BigDecimal("1000"), schedule.cashFlows().get(3).principalAmount());
        assertTrue(schedule.cashFlows().stream().allMatch(c -> !c.paymentDate().isAfter(sample().maturityDate())));
    }

    @Test void supportsIrregularFirstAndLastCouponPeriods() {
        Bond irregular = new Bond(UUID.randomUUID(), "Stub Bond", new BigDecimal("1000"), new BigDecimal("0.05"),
                LocalDate.of(2024, 1, 15), LocalDate.of(2026, 1, 1), PaymentFrequency.SEMI_ANNUAL,
                "INR", DayCountConvention.ACT_365_FIXED, BusinessDayConvention.FOLLOWING,
                LocalDate.of(2024, 4, 1), LocalDate.of(2025, 10, 1));
        CashFlowSchedule schedule = CashFlowScheduleGenerator.generate(irregular, LocalDate.of(2024, 1, 15), Set.of());
        assertEquals(LocalDate.of(2024, 4, 1), schedule.cashFlows().get(0).paymentDate());
        assertEquals(LocalDate.of(2025, 10, 1), schedule.cashFlows().get(schedule.cashFlows().size() - 2).paymentDate());
        assertEquals(LocalDate.of(2026, 1, 1), schedule.cashFlows().get(schedule.cashFlows().size() - 1).paymentDate());
    }

    @Test void firstCouponDateAnchorsFollowingRegularPeriods() {
        Bond firstStub = new Bond(UUID.randomUUID(), "First Stub", new BigDecimal("1000"), new BigDecimal("0.05"),
                LocalDate.of(2024, 1, 15), LocalDate.of(2026, 1, 1), PaymentFrequency.SEMI_ANNUAL,
                "INR", DayCountConvention.ACT_365_FIXED, BusinessDayConvention.FOLLOWING,
                LocalDate.of(2024, 4, 1), null);
        CashFlowSchedule schedule = CashFlowScheduleGenerator.generate(firstStub, LocalDate.of(2024, 1, 15), Set.of());
        assertEquals(LocalDate.of(2024, 4, 1), schedule.cashFlows().get(0).paymentDate());
        assertEquals(LocalDate.of(2024, 10, 1), schedule.cashFlows().get(1).paymentDate());
        assertEquals(LocalDate.of(2025, 4, 1), schedule.cashFlows().get(2).paymentDate());
    }

    @Test void followingConventionMovesWeekendForward() {
        LocalDate saturday = LocalDate.of(2024, 6, 1);
        assertEquals(LocalDate.of(2024, 6, 3), CashFlowScheduleGenerator.adjust(saturday, BusinessDayConvention.FOLLOWING, Set.of()));
    }

    @Test void holidayIsNotABusinessDay() {
        LocalDate holiday = LocalDate.of(2024, 6, 3);
        assertEquals(LocalDate.of(2024, 6, 4), CashFlowScheduleGenerator.adjust(holiday, BusinessDayConvention.FOLLOWING, Set.of(holiday)));
    }
}
