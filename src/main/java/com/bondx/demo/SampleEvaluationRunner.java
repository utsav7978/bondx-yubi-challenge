package com.bondx.demo;

import com.bondx.api.ApiDtos.PriceRequest;
import com.bondx.service.ValuationService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;
import java.time.LocalDate;
import java.util.UUID;

/** Runs the seeded sample valuation when the Docker Compose demo profile is enabled. */
@Component
@Profile("demo")
public class SampleEvaluationRunner implements ApplicationRunner {
    private static final Logger log = LoggerFactory.getLogger(SampleEvaluationRunner.class);
    private static final UUID SAMPLE_BOND = UUID.fromString("11111111-1111-1111-1111-111111111111");
    private static final UUID SAMPLE_CURVE = UUID.fromString("22222222-2222-2222-2222-222222222222");
    private final ValuationService valuations;

    public SampleEvaluationRunner(ValuationService valuations) { this.valuations = valuations; }

    @Override public void run(ApplicationArguments args) {
        var result = valuations.price(SAMPLE_BOND, new PriceRequest(SAMPLE_CURVE, LocalDate.of(2026, 1, 1)));
        log.info("BondX sample evaluation completed: bondId={}, cleanPrice={}, dirtyPrice={}, ytm={}",
                SAMPLE_BOND, result.cleanPrice(), result.dirtyPrice(), result.yieldToMaturity());
    }
}
