package com.bondx.engine;
import java.time.LocalDate; import java.util.List;
public record CashFlowSchedule(List<CashFlow> cashFlows, LocalDate previousCouponDate, LocalDate nextCouponDate) {
 public CashFlowSchedule { cashFlows=List.copyOf(cashFlows); }
}
