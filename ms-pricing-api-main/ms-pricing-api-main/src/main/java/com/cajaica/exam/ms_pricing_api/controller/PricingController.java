package com.cajaica.exam.ms_pricing_api.controller;

import com.cajaica.exam.ms_pricing_api.dto.PricingRequest;
import com.cajaica.exam.ms_pricing_api.dto.PricingResponse;
import com.cajaica.exam.ms_pricing_api.service.PricingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/api/pricing")
@RequiredArgsConstructor
@Slf4j
public class PricingController {

    private final PricingService pricingService;

    @PostMapping("/getRate")
    public Mono<ResponseEntity<PricingResponse>> getRate(@Valid @RequestBody PricingRequest request) {

        log.info("Start Controller [getRate]");

        return pricingService.calculateRate(request)
                .map(ResponseEntity::ok)
                .onErrorResume(IllegalArgumentException.class, ex ->
                        Mono.just(ResponseEntity.badRequest().build())
                );
    }

}
