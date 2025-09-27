package com.cajaica.exam.ms_pricing_api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record PricingRequest(

        @NotNull(message = "Loan amount is required")
        @DecimalMin(value = "1000.00", message = "Loan amount must be at least 1000")
        BigDecimal loanAmount,

        @NotNull(message = "Term is required")
        @Positive(message = "Term must be a positive number")
        Integer term
) {}
