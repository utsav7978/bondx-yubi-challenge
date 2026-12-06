package com.bondx.engine;
import java.math.BigDecimal; import java.time.LocalDate;
public record CashFlow(LocalDate paymentDate, BigDecimal couponAmount, BigDecimal principalAmount) {
 public BigDecimal total(){return couponAmount.add(principalAmount);}
}
