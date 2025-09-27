package com.cajaica.exam.ms_pricing_api.repository;

import com.cajaica.exam.ms_pricing_api.model.Pricing;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PricingRepository extends ReactiveCrudRepository<Pricing, Long> {

}
