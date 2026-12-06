package com.bondx.engine;
import com.bondx.domain.DayCountConvention; import java.math.*; import java.time.*; import java.time.temporal.ChronoUnit;
public final class DayCountCalculator {
 private static final MathContext MC = new MathContext(16, RoundingMode.HALF_EVEN);
 private DayCountCalculator() {}
 public static BigDecimal yearFraction(LocalDate start, LocalDate end, DayCountConvention convention) {
  if(start==null||end==null||convention==null||end.isBefore(start)) throw new IllegalArgumentException("Dates and convention must be valid; end must not precede start");
  if(start.equals(end)) return BigDecimal.ZERO;
  return switch(convention) {
   case ACT_360 -> BigDecimal.valueOf(ChronoUnit.DAYS.between(start,end)).divide(BigDecimal.valueOf(360), MC);
   case ACT_365_FIXED -> BigDecimal.valueOf(ChronoUnit.DAYS.between(start,end)).divide(BigDecimal.valueOf(365), MC);
   case THIRTY_360 -> thirty360(start,end).divide(BigDecimal.valueOf(360), MC);
   case ACT_ACT -> actActIsda(start,end);
  };
 }
 private static BigDecimal thirty360(LocalDate s, LocalDate e) {
  boolean startLastFeb = s.getMonthValue()==2 && s.getDayOfMonth()==s.lengthOfMonth();
  boolean endLastFeb = e.getMonthValue()==2 && e.getDayOfMonth()==e.lengthOfMonth();
  int d1=s.getDayOfMonth(), d2=e.getDayOfMonth();
  if(startLastFeb || d1==31) d1=30;
  if(endLastFeb && (startLastFeb || d1==30)) d2=30;
  else if(d2==31 && d1==30) d2=30;
  long days=(e.getYear()-s.getYear())*360L+(e.getMonthValue()-s.getMonthValue())*30L+(d2-d1);
  return BigDecimal.valueOf(days);
 }
 // ACT/ACT ISDA: split at calendar-year boundaries; each segment uses 365 or 366 denominator.
 private static BigDecimal actActIsda(LocalDate s, LocalDate e) {
  BigDecimal total=BigDecimal.ZERO; LocalDate cursor=s;
  while(cursor.isBefore(e)) { LocalDate boundary=LocalDate.of(cursor.getYear()+1,1,1); LocalDate stop=e.isBefore(boundary)?e:boundary;
   long days=ChronoUnit.DAYS.between(cursor,stop); int denom=Year.isLeap(cursor.getYear())?366:365;
   total=total.add(BigDecimal.valueOf(days).divide(BigDecimal.valueOf(denom),MC)); cursor=stop;
  } return total;
 }
}
