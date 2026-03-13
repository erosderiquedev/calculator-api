package com.eros.wit.rest.controller;

import com.eros.wit.rest.dto.CalculationRequest;
import com.eros.wit.rest.dto.CalculationResponse;
import com.eros.wit.rest.filter.RequestIdFilter;
import com.eros.wit.rest.service.KafkaProducerService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;

@Slf4j
@RequiredArgsConstructor
@RestController
public class CalculatorController {

    private final KafkaProducerService kafkaProducerService;

    @GetMapping("/sum")
    public ResponseEntity<CalculationResponse> sum(
            @RequestParam BigDecimal a,
            @RequestParam BigDecimal b,
            HttpServletRequest httpRequest) {
        return handleOperation("sum", a, b);
    }

    @GetMapping("/subtraction")
    public ResponseEntity<CalculationResponse> subtraction(
            @RequestParam BigDecimal a,
            @RequestParam BigDecimal b,
            HttpServletRequest httpRequest) {
        return handleOperation("subtraction", a, b);
    }

    @GetMapping("/multiplication")
    public ResponseEntity<CalculationResponse> multiplication(
            @RequestParam BigDecimal a,
            @RequestParam BigDecimal b,
            HttpServletRequest httpRequest) {
        return handleOperation("multiplication", a, b);
    }

    @GetMapping("/division")
    public ResponseEntity<CalculationResponse> division(
            @RequestParam BigDecimal a,
            @RequestParam BigDecimal b,
            HttpServletRequest httpRequest) {
        return handleOperation("division", a, b);
    }

    private ResponseEntity<CalculationResponse> handleOperation(String operation, BigDecimal a, BigDecimal b) {
        String requestId = MDC.get(RequestIdFilter.MDC_REQUEST_ID_KEY);
        log.info("Received {} request | a={} b={} requestId={}", operation, a, b, requestId);

        try {
            CalculationRequest request = CalculationRequest.builder()
                    .requestId(requestId)
                    .operation(operation)
                    .a(a)
                    .b(b)
                    .build();

            CalculationResponse response = kafkaProducerService.sendAndReceive(request);

            if (response.getError() != null) {
                log.warn("Operation {} returned error: {} | requestId={}", operation, response.getError(), requestId);
                return ResponseEntity.badRequest().body(response);
            }

            log.info("Operation {} completed successfully | result={} requestId={}", operation, response.getResult(), requestId);
            return ResponseEntity.ok(response);

        } catch (Exception e) {
            log.error("Failed to process {} operation | requestId={}", operation, requestId, e);
            return ResponseEntity.internalServerError()
                    .body(CalculationResponse.builder()
                            .error("Internal server error: " + e.getMessage())
                            .build());
        }
    }
}
