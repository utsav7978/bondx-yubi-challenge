package com.bondx.bench;

import com.bondx.domain.*;
import com.bondx.engine.*;
import org.openjdk.jmh.annotations.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;
import java.util.concurrent.TimeUnit;

@State(Scope.Benchmark)
@BenchmarkMode({Mode.Throughput, Mode.SampleTime})
@OutputTimeUnit(TimeUnit.MICROSECONDS)
@Warmup(iterations = 5)
@Measurement(iterations = 10)
@Fork(2)
public class PricingBenchmark {
    private Bond bond;
    private MarketCurve curve;
    private BondPricingEngine engine;

    @Setup
    public void setup() {
        LocalDate date = LocalDate.of(2026, 1, 1);
        bond = new Bond(java.util.UUID.fromString("00000000-0000-0000-0000-000000000001"),
                "Benchmark 20Y", new BigDecimal("1000"), new BigDecimal("0.045"), date.minusYears(1),
                date.plusYears(20), PaymentFrequency.SEMI_ANNUAL, "INR", DayCountConvention.ACT_ACT,
                BusinessDayConvention.MODIFIED_FOLLOWING);
        curve = new MarketCurve(date, java.util.List.of(
                new MarketCurve.Node(BigDecimal.ZERO, new BigDecimal("0.04")),
                new MarketCurve.Node(BigDecimal.ONE, new BigDecimal("0.041")),
                new MarketCurve.Node(new BigDecimal("5"), new BigDecimal("0.043")),
                new MarketCurve.Node(new BigDecimal("10"), new BigDecimal("0.044")),
                new MarketCurve.Node(new BigDecimal("20"), new BigDecimal("0.045"))));
        engine = new BondPricingEngine();
    }

    @Benchmark
    public BondPricingResult priceTwentyYearBond() {
        return engine.price(bond, curve.valuationDate(), curve, Set.of());
    }
}
