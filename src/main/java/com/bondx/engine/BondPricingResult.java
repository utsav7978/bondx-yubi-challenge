package com.bondx.engine;
import java.math.BigDecimal; import java.util.List;
public record BondPricingResult(BigDecimal dirtyPrice, BigDecimal accruedInterest, BigDecimal cleanPrice, List<CashFlow> cashFlows) { public BondPricingResult { cashFlows=List.copyOf(cashFlows); } }
