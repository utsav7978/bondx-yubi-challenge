package com.bondx.api;
import com.bondx.api.ApiDtos.*; import com.bondx.service.MarketService; import jakarta.validation.Valid; import org.springframework.web.bind.annotation.*;
@RestController @RequestMapping("/api/v1/market-snapshots") public class MarketController {private final MarketService service;public MarketController(MarketService s){service=s;} @PostMapping public ApiResponse<MarketView> create(@Valid @RequestBody MarketRequest r){return ApiResponse.ok(service.create(r));}}
