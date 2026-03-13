package com.eros.wit.calculator.service;

import java.math.BigDecimal;

public interface CalculatorService {

    BigDecimal sum(BigDecimal a, BigDecimal b);

    BigDecimal subtraction(BigDecimal a, BigDecimal b);

    BigDecimal multiplication(BigDecimal a, BigDecimal b);

    BigDecimal divide(BigDecimal a, BigDecimal b);
}
