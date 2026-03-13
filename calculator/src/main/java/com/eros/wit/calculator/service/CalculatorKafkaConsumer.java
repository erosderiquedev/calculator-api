package com.eros.wit.calculator.service;

import com.eros.wit.calculator.dto.CalculationRequest;
import com.eros.wit.calculator.dto.CalculationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.apache.kafka.common.header.Header;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.SendTo;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;

@Slf4j
@RequiredArgsConstructor
@Component
public class CalculatorKafkaConsumer {

    private static final String MDC_REQUEST_ID_KEY = "requestId";

    private final CalculatorService calculatorService;

    @KafkaListener(
            topics = "${kafka.topic.request}",
            groupId = "${spring.kafka.consumer.group-id}",
            containerFactory = "kafkaListenerContainerFactory"
    )
    @SendTo
    public CalculationResponse handleCalculationRequest(ConsumerRecord<String, CalculationRequest> record) {
        CalculationRequest request = record.value();

        // Propagate requestId through MDC for correlated logging
        Header requestIdHeader = record.headers().lastHeader(MDC_REQUEST_ID_KEY);
        String requestId = requestIdHeader != null
                ? new String(requestIdHeader.value(), StandardCharsets.UTF_8)
                : request.getRequestId();

        MDC.put(MDC_REQUEST_ID_KEY, requestId);

        try {
            log.info("Received calculation request | operation={} a={} b={} requestId={}",
                    request.getOperation(), request.getA(), request.getB(), requestId);

            BigDecimal result = calculate(request);

            log.info("Calculation successful | operation={} result={} requestId={}",
                    request.getOperation(), result, requestId);

            return CalculationResponse.builder()
                    .result(result)
                    .build();

        } catch (ArithmeticException e) {
            log.warn("Arithmetic error | operation={} error={} requestId={}",
                    request.getOperation(), e.getMessage(), requestId);
            return CalculationResponse.builder()
                    .error(e.getMessage())
                    .build();

        } catch (Exception e) {
            log.error("Unexpected error processing request | operation={} requestId={}",
                    request.getOperation(), requestId, e);
            return CalculationResponse.builder()
                    .error("Internal error: " + e.getMessage())
                    .build();

        } finally {
            MDC.remove(MDC_REQUEST_ID_KEY);
        }
    }

    private BigDecimal calculate(CalculationRequest request) {
        return switch (request.getOperation().toLowerCase()) {
            case "sum"            -> calculatorService.sum(request.getA(), request.getB());
            case "subtraction"    -> calculatorService.subtraction(request.getA(), request.getB());
            case "multiplication" -> calculatorService.multiplication(request.getA(), request.getB());
            case "division"       -> calculatorService.divide(request.getA(), request.getB());
            default -> throw new IllegalArgumentException("Unknown operation: " + request.getOperation());
        };
    }
}
