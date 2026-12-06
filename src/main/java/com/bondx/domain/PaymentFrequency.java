package com.bondx.domain;
public enum PaymentFrequency {
 ANNUAL(12), SEMI_ANNUAL(6), QUARTERLY(3), MONTHLY(1);
 private final int months; PaymentFrequency(int months){this.months=months;} public int months(){return months;}
}
