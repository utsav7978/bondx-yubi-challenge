package com.bondx.engine;
import com.bondx.domain.DayCountConvention; import org.junit.jupiter.api.Test; import java.time.*; import java.math.*; import static org.junit.jupiter.api.Assertions.*;
class DayCountCalculatorTest {
 @Test void act360CountsActualDays(){assertEquals(new BigDecimal("0.008333333333333333"),DayCountCalculator.yearFraction(LocalDate.of(2024,1,1),LocalDate.of(2024,1,4),DayCountConvention.ACT_360));}
 @Test void actActIsdaSplitsLeapYear(){BigDecimal x=DayCountCalculator.yearFraction(LocalDate.of(2023,12,31),LocalDate.of(2024,1,2),DayCountConvention.ACT_ACT);assertTrue(x.subtract(new BigDecimal(1).divide(new BigDecimal(365),new MathContext(16)).add(new BigDecimal(1).divide(new BigDecimal(366),new MathContext(16)))).abs().compareTo(new BigDecimal("1E-15"))<0);}
 @Test void thirty360UsesThirtyDayMonths(){assertEquals(new BigDecimal("0.08333333333333333"),DayCountCalculator.yearFraction(LocalDate.of(2024,1,30),LocalDate.of(2024,2,29),DayCountConvention.THIRTY_360));}
 @Test void rejectsReverseDates(){assertThrows(IllegalArgumentException.class,()->DayCountCalculator.yearFraction(LocalDate.now(),LocalDate.now().minusDays(1),DayCountConvention.ACT_365_FIXED));}
}
