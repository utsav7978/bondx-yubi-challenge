package com.bondx.engine;
import com.bondx.domain.*; import java.math.*; import java.time.*; import java.util.*;
public final class BondPricingEngine {
 private static final MathContext MC=new MathContext(20,RoundingMode.HALF_EVEN); private static final int SCALE=10;
 public BondPricingResult price(Bond bond, LocalDate valuationDate, MarketCurve curve, Set<LocalDate> holidays) {
  if (valuationDate==null || !valuationDate.isBefore(bond.maturityDate())) throw new IllegalArgumentException("Valuation date must be before maturity");
  if(!curve.valuationDate().equals(valuationDate)) throw new IllegalArgumentException("Market curve valuation date does not match request date");
  CashFlowSchedule schedule=CashFlowScheduleGenerator.generate(bond,valuationDate,holidays); BigDecimal pv=BigDecimal.ZERO;
  for(CashFlow cf:schedule.cashFlows()) { BigDecimal t=DayCountCalculator.yearFraction(valuationDate,cf.paymentDate(),DayCountConvention.ACT_365_FIXED); BigDecimal r=curve.rateAt(t); pv=pv.add(cf.total().multiply(discount(r,t),MC),MC); }
  BigDecimal accrued=accrued(bond,valuationDate); BigDecimal dirty=pv.setScale(SCALE,RoundingMode.HALF_EVEN); BigDecimal clean=dirty.subtract(accrued).setScale(SCALE,RoundingMode.HALF_EVEN);
  return new BondPricingResult(dirty,accrued.setScale(SCALE,RoundingMode.HALF_EVEN),clean,schedule.cashFlows());
 }
 public PriceSensitivityResult priceSensitivity(Bond bond, LocalDate valuationDate, MarketCurve curve, Set<LocalDate> holidays) {
  BigDecimal oneBp = new BigDecimal("0.0001");
  BigDecimal base = price(bond, valuationDate, curve, holidays).dirtyPrice();
  BigDecimal up = price(bond, valuationDate, curve.parallelShift(oneBp), holidays).dirtyPrice();
  BigDecimal down = price(bond, valuationDate, curve.parallelShift(oneBp.negate()), holidays).dirtyPrice();
  BigDecimal dv01 = down.subtract(up).divide(BigDecimal.valueOf(2), MC).setScale(SCALE, RoundingMode.HALF_EVEN);
  BigDecimal duration = down.subtract(up).divide(base.multiply(oneBp).multiply(BigDecimal.valueOf(2)), MC);
  return new PriceSensitivityResult(base, up, down, dv01, duration);
 }

 public BigDecimal accruedInterest(Bond bond, LocalDate valuationDate) {
  if (valuationDate==null || !valuationDate.isBefore(bond.maturityDate())) throw new IllegalArgumentException("Valuation date must be before maturity");
  return accrued(bond, valuationDate).setScale(SCALE, RoundingMode.HALF_EVEN);
 }
 private BigDecimal accrued(Bond b,LocalDate date) {
  if(!date.isAfter(b.issueDate())||!date.isBefore(b.maturityDate())) return BigDecimal.ZERO;
  List<LocalDate> dates = CashFlowScheduleGenerator.contractualDates(b);
  LocalDate prev = b.issueDate();
  for (int i = 1; i < dates.size(); i++) {
   if (!date.isBefore(dates.get(i))) prev = dates.get(i);
   else { break; }
  }
  BigDecimal elapsed=DayCountCalculator.yearFraction(prev,date,b.dayCount());
  BigDecimal coupon=b.faceValue().multiply(b.couponRate()).multiply(elapsed,MC);
  return coupon;
 }
 private BigDecimal discount(BigDecimal annualRate,BigDecimal t) {
  // Annual-compounded zero rates. StrictMath.pow is used only for fractional exponentiation;
  // input/output cross the transcendental boundary through decimal strings, then BigDecimal.
  double base=1.0d+annualRate.doubleValue(); double exponent=t.doubleValue();
  if(base<=0||!Double.isFinite(base)||!Double.isFinite(exponent)) throw new ArithmeticException("Invalid discount factor inputs");
  double factor=1.0d/StrictMath.pow(base,exponent); if(!Double.isFinite(factor))throw new ArithmeticException("Non-finite discount factor");
  return new BigDecimal(Double.toString(factor),MC);
 }
 public BigDecimal yieldToMaturity(Bond bond,LocalDate valuationDate,BigDecimal dirtyPrice,Set<LocalDate> holidays) {
  if(dirtyPrice==null||dirtyPrice.signum()<=0)throw new IllegalArgumentException("Dirty price must be positive");
  List<CashFlow> flows=CashFlowScheduleGenerator.generate(bond,valuationDate,holidays).cashFlows(); if(flows.isEmpty())throw new IllegalArgumentException("No future cash flows");
  BigDecimal lo= new BigDecimal("-0.95"), hi=new BigDecimal("5.0");
  if (presentValue(flows, valuationDate, lo).compareTo(dirtyPrice) < 0 || presentValue(flows, valuationDate, hi).compareTo(dirtyPrice) > 0)
   throw new IllegalArgumentException("Dirty price is outside the supported YTM solver bracket (-95%, 500%)");
  for(int i=0;i<200;i++){BigDecimal mid=lo.add(hi).divide(BigDecimal.valueOf(2),MC);BigDecimal pv=presentValue(flows,valuationDate,mid); if(pv.compareTo(dirtyPrice)>0)lo=mid;else hi=mid; if(hi.subtract(lo).abs().compareTo(new BigDecimal("1E-14"))<0)return mid;}
  throw new ArithmeticException("Yield-to-maturity solver did not converge within 200 iterations");
 }
 private BigDecimal presentValue(List<CashFlow> flows, LocalDate valuationDate, BigDecimal yield) {
  BigDecimal pv=BigDecimal.ZERO;
  for(CashFlow cf:flows){BigDecimal t=DayCountCalculator.yearFraction(valuationDate,cf.paymentDate(),DayCountConvention.ACT_365_FIXED);pv=pv.add(cf.total().multiply(discount(yield,t),MC),MC);}
  return pv;
 }
}
