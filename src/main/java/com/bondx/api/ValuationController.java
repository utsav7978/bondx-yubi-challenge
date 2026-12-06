package com.bondx.api;
import com.bondx.api.ApiDtos.*; import com.bondx.domain.*; import com.bondx.engine.*; import com.bondx.persistence.ValuationEntity; import com.bondx.service.*; import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*; import java.math.*; import java.util.*;
@RestController @RequestMapping("/api/v1") public class ValuationController {
 private final ValuationService service; private final BondService bonds; private final BondPricingEngine pricing=new BondPricingEngine(); private final PriceElasticityEngine elasticity=new PriceElasticityEngine();
 public ValuationController(ValuationService s,BondService b){service=s;bonds=b;}
 @PostMapping("/bonds/{id}/valuations") public ApiResponse<PriceView> price(@PathVariable UUID id,@Valid @RequestBody PriceRequest r){return ApiResponse.ok(service.price(id,r));}
 @PostMapping("/bonds/{id}/sensitivity") public ApiResponse<PriceSensitivityResult> sensitivity(@PathVariable UUID id,@Valid @RequestBody PriceRequest r){return ApiResponse.ok(service.sensitivity(id,r));}
 @GetMapping("/bonds/{id}/valuations") public ApiResponse<List<ValuationEntityView>> history(@PathVariable UUID id){return ApiResponse.ok(service.history(id).stream().map(e->new ValuationEntityView(e.getId(),e.getValuationDate(),e.getDirtyPrice(),e.getAccruedInterest(),e.getCleanPrice(),e.getYieldToMaturity())).toList());}
 @PostMapping("/bonds/{id}/cash-flows") public ApiResponse<List<CashFlowView>> cashFlows(@PathVariable UUID id,@Valid @RequestBody DateRequest r){Bond b=BondService.toDomain(bonds.get(id));return ApiResponse.ok(CashFlowScheduleGenerator.generate(b,r.valuationDate(),Set.of()).cashFlows().stream().map(c->new CashFlowView(c.paymentDate(),c.couponAmount(),c.principalAmount(),c.total())).toList());}
 @PostMapping("/bonds/{id}/accrued-interest") public ApiResponse<BigDecimal> accruedInterest(@PathVariable UUID id,@Valid @RequestBody DateRequest r){Bond b=BondService.toDomain(bonds.get(id));return ApiResponse.ok(pricing.accruedInterest(b,r.valuationDate()));}
 @PostMapping("/bonds/{id}/yield-to-maturity") public ApiResponse<BigDecimal> yieldToMaturity(@PathVariable UUID id,@Valid @RequestBody YieldRequest r){Bond b=BondService.toDomain(bonds.get(id));return ApiResponse.ok(pricing.yieldToMaturity(b,r.valuationDate(),r.dirtyPrice(),Set.of()));}
 @PostMapping("/elasticity") public ApiResponse<Map<String,BigDecimal>> elasticity(@Valid @RequestBody ElasticityRequest r){return ApiResponse.ok(Map.of("estimatedDemand",elasticity.estimate(r.price(),r.referencePrice(),r.referenceDemand(),r.elasticity())));}
 public record ValuationEntityView(UUID id,java.time.LocalDate valuationDate,BigDecimal dirtyPrice,BigDecimal accruedInterest,BigDecimal cleanPrice,BigDecimal yieldToMaturity){}
}
