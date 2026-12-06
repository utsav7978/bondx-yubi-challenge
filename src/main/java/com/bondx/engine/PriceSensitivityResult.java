package com.bondx.engine;

import java.math.BigDecimal;

/** Parallel-curve +1bp/-1bp repricing; DV01 is the approximate price change per 1bp. */
public record PriceSensitivityResult(BigDecimal baseDirtyPrice, BigDecimal priceAtPlusOneBp,
                                     BigDecimal priceAtMinusOneBp, BigDecimal dv01,
                                     BigDecimal modifiedDuration) { }
