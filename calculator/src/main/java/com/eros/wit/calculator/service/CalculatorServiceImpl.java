package com.eros.wit.calculator.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.MathContext;

@Slf4j
@Service
public class CalculatorServiceImpl implements CalculatorService {

    private static final MathContext MATH_CONTEXT = MathContext.DECIMAL128;

    @Override
    public BigDecimal sum(BigDecimal a, BigDecimal b) {
        log.debug("Performing sum: {} + {}", a, b);
        BigDecimal result = a.add(b);
        log.debug("Sum result: {}", result);
        return result;
    }

    @Override
    public BigDecimal subtraction(BigDecimal a, BigDecimal b) {
        log.debug("Performing subtraction: {} - {}", a, b);
        BigDecimal result = a.subtract(b, MATH_CONTEXT);
        log.debug("Subtraction result: {}", result);
        return result;
    }

    @Override
    public BigDecimal multiplication(BigDecimal a, BigDecimal b) {
        log.debug("Performing multiplication: {} * {}", a, b);
        BigDecimal result = a.multiply(b, MATH_CONTEXT);
        log.debug("Multiplication result: {}", result);
        return result;
    }

    @Override
    public BigDecimal divide(BigDecimal a, BigDecimal b) {
        log.debug("Performing division: {} / {}", a, b);
        if (b.compareTo(BigDecimal.ZERO) == 0) {
            log.warn("Division by zero attempted: {} / {}", a, b);
            throw new ArithmeticException("Division by zero is not allowed");
        }
        BigDecimal result = a.divide(b, MATH_CONTEXT);
        log.debug("Division result: {}", result);
        return result;
    }
}
