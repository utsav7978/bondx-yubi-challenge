package com.bondx.engine;

import com.bondx.domain.*;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class BondPricingConcurrencyTest {
    @Test void sharedStatelessEngineProducesIdenticalConcurrentResults() throws Exception {
        LocalDate date = LocalDate.of(2025, 3, 1);
        Bond bond = new Bond(UUID.fromString("00000000-0000-0000-0000-000000000004"), "Concurrent",
                new BigDecimal("1000"), new BigDecimal("0.05"), LocalDate.of(2024, 1, 1),
                LocalDate.of(2030, 1, 1), PaymentFrequency.SEMI_ANNUAL, "INR",
                DayCountConvention.ACT_365_FIXED, BusinessDayConvention.FOLLOWING);
        MarketCurve curve = new MarketCurve(date, List.of(new MarketCurve.Node(BigDecimal.ZERO, new BigDecimal("0.04")),
                new MarketCurve.Node(new BigDecimal("10"), new BigDecimal("0.045"))));
        BondPricingEngine engine = new BondPricingEngine();
        BondPricingResult expected = engine.price(bond, date, curve, Set.of());
        ExecutorService pool = Executors.newFixedThreadPool(8);
        try {
            List<Future<BondPricingResult>> results = java.util.stream.IntStream.range(0, 100)
                    .mapToObj(i -> pool.submit(() -> engine.price(bond, date, curve, Set.of()))).toList();
            for (Future<BondPricingResult> result : results) assertEquals(expected, result.get(10, TimeUnit.SECONDS));
        } finally { pool.shutdownNow(); }
    }
}
