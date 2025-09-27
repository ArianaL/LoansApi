package com.cajaica.exam.ms_pricing_api.service;

import com.cajaica.exam.ms_pricing_api.dto.PricingRequest;
import com.cajaica.exam.ms_pricing_api.dto.PricingResponse;
import reactor.core.publisher.Mono;

public interface PricingService {

    Mono<PricingResponse> calculateRate(PricingRequest req);

}
