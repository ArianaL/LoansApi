package com.cajaica.exam.ms_pricing_api.service;

import com.cajaica.exam.ms_pricing_api.dto.PricingRequest;
import com.cajaica.exam.ms_pricing_api.dto.PricingResponse;
import com.cajaica.exam.ms_pricing_api.model.Pricing;
import com.cajaica.exam.ms_pricing_api.repository.PricingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.math.RoundingMode;

@Service
@RequiredArgsConstructor
public class PricingServiceImpl implements PricingService {

    private final PricingRepository repository;

    private static final int SCALE_CALC = 16;
    private static final int SCALE_RESULT = 2;
    private static final RoundingMode ROUNDING_MODE = RoundingMode.HALF_UP;

    @Override
    public Mono<PricingResponse> calculateRate(PricingRequest req) {
        BigDecimal requestedAmount = req.loanAmount();
        int termMonths = req.term();

        return repository.findAll()
                .filter(p -> isAmountInRange(requestedAmount, p))
                .next()
                .map(pricing  -> {
                    BigDecimal ratePercent = pricing.getRate();
                    BigDecimal monthlyRateDecimal = convertAnnualPercentToMonthlyDecimal(ratePercent);
                    BigDecimal monthlyPayment = calculateMonthlyPayment(requestedAmount, termMonths, monthlyRateDecimal);
                    return new PricingResponse(monthlyPayment, ratePercent);
                })
                .switchIfEmpty(Mono.error(new RuntimeException("No hay tasa disponible para el monto " + requestedAmount)));

    }

    // ---------- Helpers ----------

    private boolean isAmountInRange(BigDecimal amount, Pricing p) {
        BigDecimal min = p.getLoanAmountMin();
        BigDecimal max = p.getLoanAmountMax();

        boolean greaterOrEqualMin = amount.compareTo(min) >= 0;
        boolean lessOrEqualMax = (max == null) || (amount.compareTo(max) <= 0);

        return greaterOrEqualMin && lessOrEqualMax;
    }

    private BigDecimal convertAnnualPercentToMonthlyDecimal(BigDecimal ratePercent) {
        if (ratePercent == null || ratePercent.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return ratePercent
                .divide(BigDecimal.valueOf(100), SCALE_CALC, ROUNDING_MODE)
                .divide(BigDecimal.valueOf(12), SCALE_CALC, ROUNDING_MODE);
    }

    private BigDecimal calculateMonthlyPayment(BigDecimal principal, int months, BigDecimal monthlyRate) {
        if (months <= 0) throw new IllegalArgumentException("El plazo debe ser mayor a 0");
        if (monthlyRate == null) monthlyRate = BigDecimal.ZERO;

        if (monthlyRate.compareTo(BigDecimal.ZERO) == 0) {
            return principal.divide(BigDecimal.valueOf(months), SCALE_RESULT, ROUNDING_MODE);
        }

        double i = monthlyRate.doubleValue();
        double P = principal.doubleValue();
        double n = months;

        double cuotaDouble = P * (i / (1 - Math.pow(1 + i, -n)));

        return BigDecimal.valueOf(cuotaDouble).setScale(SCALE_RESULT, ROUNDING_MODE);
    }

}
