package com.bondx.engine;

import com.bondx.domain.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class BondPricingEngineTest {
    private Bond bond() {
        return new Bond(UUID.fromString("00000000-0000-0000-0000-000000000003"), "Pricing Test",
                new BigDecimal("1000"), new BigDecimal("0.05"), LocalDate.of(2024, 1, 1),
                LocalDate.of(2028, 1, 1), PaymentFrequency.SEMI_ANNUAL, "INR",
                DayCountConvention.ACT_365_FIXED, BusinessDayConvention.FOLLOWING);
    }

    @Test void sameInputsProduceSamePriceAndCleanDirtyIdentity() {
        LocalDate date = LocalDate.of(2025, 3, 1);
        MarketCurve curve = new MarketCurve(date, List.of(
                new MarketCurve.Node(BigDecimal.ZERO, new BigDecimal("0.04")),
                new MarketCurve.Node(new BigDecimal("10"), new BigDecimal("0.04"))));
        BondPricingEngine engine = new BondPricingEngine();
        BondPricingResult first = engine.price(bond(), date, curve, Set.of());
        BondPricingResult second = engine.price(bond(), date, curve, Set.of());
        assertEquals(first, second);
        assertTrue(first.dirtyPrice().subtract(first.cleanPrice()).subtract(first.accruedInterest()).abs().compareTo(new BigDecimal("0.0000000001")) <= 0);
        assertTrue(first.dirtyPrice().signum() > 0);
        assertTrue(first.accruedInterest().signum() >= 0);
    }

    @Test void parallelRateIncreaseReducesBondPrice() {
        LocalDate date = LocalDate.of(2025, 3, 1);
        MarketCurve curve = new MarketCurve(date, List.of(
                new MarketCurve.Node(BigDecimal.ZERO, new BigDecimal("0.04")),
                new MarketCurve.Node(new BigDecimal("10"), new BigDecimal("0.04"))));
        PriceSensitivityResult sensitivity = new BondPricingEngine().priceSensitivity(bond(), date, curve, Set.of());
        assertTrue(sensitivity.priceAtPlusOneBp().compareTo(sensitivity.baseDirtyPrice()) < 0);
        assertTrue(sensitivity.priceAtMinusOneBp().compareTo(sensitivity.baseDirtyPrice()) > 0);
        assertTrue(sensitivity.dv01().signum() > 0);
        assertTrue(sensitivity.modifiedDuration().signum() > 0);
    }

    @Test void rejectsCurveFromDifferentValuationDate() {
        LocalDate date = LocalDate.of(2025, 3, 1);
        MarketCurve curve = new MarketCurve(date.minusDays(1), List.of(new MarketCurve.Node(BigDecimal.ZERO, new BigDecimal("0.04"))));
        assertThrows(IllegalArgumentException.class, () -> new BondPricingEngine().price(bond(), date, curve, Set.of()));
    }
}
