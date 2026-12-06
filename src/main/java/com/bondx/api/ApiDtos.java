package com.bondx.api;
import jakarta.validation.constraints.*; import java.math.BigDecimal; import java.time.LocalDate; import java.util.*;
import jakarta.validation.Valid;
public final class ApiDtos { private ApiDtos(){}
 public record BondRequest(@NotBlank String name,@NotNull @DecimalMin("0.00000001") BigDecimal faceValue,@NotNull @DecimalMin("0") BigDecimal couponRate,@NotNull LocalDate issueDate,@NotNull LocalDate maturityDate,@NotBlank String frequency,@NotBlank @Pattern(regexp="[A-Z]{3}") String currency,@NotBlank String dayCount,@NotBlank String businessDayConvention,LocalDate firstCouponDate,LocalDate lastCouponDate){}
 public record CurveNode(@NotNull @DecimalMin("0") BigDecimal year,@NotNull @DecimalMin("-0.99") BigDecimal zeroRate){}
 public record MarketRequest(@NotNull LocalDate valuationDate,@NotEmpty List<@Valid CurveNode> nodes,String description){}
 public record PriceRequest(@NotNull UUID marketSnapshotId,@NotNull LocalDate valuationDate){}
 public record DateRequest(@NotNull LocalDate valuationDate){}
 public record YieldRequest(@NotNull LocalDate valuationDate,@NotNull @DecimalMin(value="0.00000001") BigDecimal dirtyPrice){}
 public record ElasticityRequest(@NotNull @DecimalMin(value="0.00000001") BigDecimal price,@NotNull @DecimalMin(value="0.00000001") BigDecimal referencePrice,@NotNull @DecimalMin("0") BigDecimal referenceDemand,@NotNull @DecimalMin("0") BigDecimal elasticity){}
 public record ApiResponse<T>(boolean success,T data,String message) { public static <T> ApiResponse<T> ok(T d){return new ApiResponse<>(true,d,"OK");} }
 public record BondView(UUID id,String name,BigDecimal faceValue,BigDecimal couponRate,LocalDate issueDate,LocalDate maturityDate,String frequency,String currency,String dayCount,String businessDayConvention,LocalDate firstCouponDate,LocalDate lastCouponDate){}
 public record MarketView(UUID id,LocalDate valuationDate,String description){}
 public record PriceView(UUID valuationId,UUID bondId,UUID marketSnapshotId,LocalDate valuationDate,BigDecimal dirtyPrice,BigDecimal accruedInterest,BigDecimal cleanPrice,BigDecimal yieldToMaturity,List<CashFlowView> cashFlows){}
 public record CashFlowView(LocalDate paymentDate,BigDecimal couponAmount,BigDecimal principalAmount,BigDecimal total){}
}
