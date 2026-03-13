package com.eros.wit.calculator;

import com.eros.wit.calculator.service.CalculatorServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

@DisplayName("CalculatorService Unit Tests")
class CalculatorServiceImplTest {

    private CalculatorServiceImpl calculatorService;

    @BeforeEach
    void setUp() {
        calculatorService = new CalculatorServiceImpl();
    }

    @Test
    @DisplayName("sum: 1 + 2 = 3")
    void sum_simple() {
        BigDecimal result = calculatorService.sum(new BigDecimal("1"), new BigDecimal("2"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("3"));
    }

    @Test
    @DisplayName("sum: negative numbers")
    void sum_negatives() {
        BigDecimal result = calculatorService.sum(new BigDecimal("-5"), new BigDecimal("-3"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("-8"));
    }

    @Test
    @DisplayName("sum: with zero")
    void sum_withZero() {
        BigDecimal result = calculatorService.sum(new BigDecimal("42"), BigDecimal.ZERO);
        assertThat(result).isEqualByComparingTo(new BigDecimal("42"));
    }

    @Test
    @DisplayName("subtraction: 5 - 3 = 2")
    void subtraction_simple() {
        BigDecimal result = calculatorService.subtraction(new BigDecimal("5"), new BigDecimal("3"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("2"));
    }

    @Test
    @DisplayName("subtraction: result is negative")
    void subtraction_negativeResult() {
        BigDecimal result = calculatorService.subtraction(new BigDecimal("3"), new BigDecimal("10"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("-7"));
    }

    @Test
    @DisplayName("subtraction: decimals")
    void subtraction_decimals() {
        BigDecimal result = calculatorService.subtraction(new BigDecimal("10.5"), new BigDecimal("3.2"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("7.3"));
    }


    @Test
    @DisplayName("multiplication: 4 * 5 = 20")
    void multiplication_simple() {
        BigDecimal result = calculatorService.multiplication(new BigDecimal("4"), new BigDecimal("5"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("20"));
    }

    @Test
    @DisplayName("multiplication: by zero")
    void multiplication_byZero() {
        BigDecimal result = calculatorService.multiplication(new BigDecimal("999"), BigDecimal.ZERO);
        assertThat(result).isEqualByComparingTo(BigDecimal.ZERO);
    }

    @Test
    @DisplayName("multiplication: negative numbers")
    void multiplication_negatives() {
        BigDecimal result = calculatorService.multiplication(new BigDecimal("-3"), new BigDecimal("-4"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("12"));
    }

    @Test
    @DisplayName("multiplication: mixed sign")
    void multiplication_mixedSign() {
        BigDecimal result = calculatorService.multiplication(new BigDecimal("-3"), new BigDecimal("4"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("-12"));
    }

    @Test
    @DisplayName("division: 10 / 2 = 5")
    void division_simple() {
        BigDecimal result = calculatorService.divide(new BigDecimal("10"), new BigDecimal("2"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("5"));
    }

    @Test
    @DisplayName("division: decimal result")
    void division_decimalResult() {
        BigDecimal result = calculatorService.divide(new BigDecimal("1"), new BigDecimal("3"));
        assertThat(result.scale()).isGreaterThan(0);
        assertThat(result.toPlainString()).startsWith("0.333333");
    }

    @Test
    @DisplayName("division: negative dividend")
    void division_negativeDividend() {
        BigDecimal result = calculatorService.divide(new BigDecimal("-10"), new BigDecimal("2"));
        assertThat(result).isEqualByComparingTo(new BigDecimal("-5"));
    }

}
