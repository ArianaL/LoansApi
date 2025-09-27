package com.cajaica.exam.ms_pricing_api.dto;

import java.math.BigDecimal;

public record PricingResponse(
        BigDecimal quote,
        BigDecimal rate
) {}
