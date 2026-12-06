package com.bondx.engine;
import java.math.*;
public final class PriceElasticityEngine {
 private static final MathContext MC=new MathContext(18,RoundingMode.HALF_EVEN);
 public BigDecimal estimate(BigDecimal price,BigDecimal referencePrice,BigDecimal referenceDemand,BigDecimal elasticity) {
  if(price==null||referencePrice==null||referenceDemand==null||elasticity==null||price.signum()<=0||referencePrice.signum()<=0||referenceDemand.signum()<0||elasticity.signum()<0) throw new IllegalArgumentException("Prices must be positive, demand and elasticity non-negative");
  double ratio=price.divide(referencePrice,MC).doubleValue(); double power=-elasticity.doubleValue(); double multiplier=StrictMath.pow(ratio,power);
  if(!Double.isFinite(multiplier))throw new ArithmeticException("Demand estimate overflow");
  return referenceDemand.multiply(new BigDecimal(Double.toString(multiplier),MC),MC);
 }
}
