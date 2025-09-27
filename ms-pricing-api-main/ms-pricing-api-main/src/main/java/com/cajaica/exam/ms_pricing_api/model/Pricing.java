package com.cajaica.exam.ms_pricing_api.model;

import lombok.Getter;
import lombok.Setter;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.math.BigDecimal;

@Table("pricing")
@Getter
@Setter
public class Pricing {

    @Id
    private Long id;

    private BigDecimal loanAmountMin;
    private BigDecimal loanAmountMax;
    private BigDecimal rate;
}
