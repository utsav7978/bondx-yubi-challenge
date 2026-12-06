package com.bondx.domain;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record Bond(UUID id, String name, BigDecimal faceValue, BigDecimal couponRate, LocalDate issueDate,
                   LocalDate maturityDate, PaymentFrequency frequency, String currency, DayCountConvention dayCount,
                   BusinessDayConvention businessDayConvention, LocalDate firstCouponDate, LocalDate lastCouponDate) {
    public Bond(UUID id, String name, BigDecimal faceValue, BigDecimal couponRate, LocalDate issueDate,
                LocalDate maturityDate, PaymentFrequency frequency, String currency, DayCountConvention dayCount,
                BusinessDayConvention businessDayConvention) {
        this(id, name, faceValue, couponRate, issueDate, maturityDate, frequency, currency, dayCount,
                businessDayConvention, null, null);
    }

    public Bond {
        if (id == null || name == null || name.isBlank() || faceValue == null || faceValue.signum() <= 0
                || couponRate == null || couponRate.signum() < 0 || issueDate == null || maturityDate == null
                || !maturityDate.isAfter(issueDate) || frequency == null || currency == null
                || !currency.matches("[A-Z]{3}") || dayCount == null || businessDayConvention == null)
            throw new IllegalArgumentException("Invalid bond terms");
        if (firstCouponDate != null && (!firstCouponDate.isAfter(issueDate) || !firstCouponDate.isBefore(maturityDate)))
            throw new IllegalArgumentException("First coupon date must be after issue and before maturity");
        if (lastCouponDate != null && (!lastCouponDate.isAfter(issueDate) || !lastCouponDate.isBefore(maturityDate)))
            throw new IllegalArgumentException("Last coupon date must be after issue and before maturity");
        if (firstCouponDate != null && lastCouponDate != null && firstCouponDate.isAfter(lastCouponDate))
            throw new IllegalArgumentException("First coupon date must not be after last coupon date");
    }
}
