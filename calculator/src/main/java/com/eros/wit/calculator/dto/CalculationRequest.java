package com.eros.wit.calculator.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CalculationRequest {

    private String requestId;
    private String operation;
    private BigDecimal a;
    private BigDecimal b;
}
