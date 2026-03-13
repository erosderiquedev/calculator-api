package com.eros.wit.rest.exception;

import com.eros.wit.rest.dto.CalculationResponse;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.requestreply.KafkaReplyTimeoutException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<CalculationResponse> handleMissingParams(MissingServletRequestParameterException ex) {
        log.warn("Missing required parameter: {}", ex.getParameterName());
        return ResponseEntity.badRequest()
                .body(CalculationResponse.builder()
                        .error("Missing required parameter: " + ex.getParameterName())
                        .build());
    }

    @ExceptionHandler(MethodArgumentTypeMismatchException.class)
    public ResponseEntity<CalculationResponse> handleTypeMismatch(MethodArgumentTypeMismatchException ex) {
        log.warn("Invalid parameter type for '{}': {}", ex.getName(), ex.getValue());
        return ResponseEntity.badRequest()
                .body(CalculationResponse.builder()
                        .error("Invalid value for parameter '" + ex.getName() + "': must be a valid decimal number")
                        .build());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<CalculationResponse> handleGenericException(Exception ex) {
        log.error("Unexpected error", ex);
        return ResponseEntity.internalServerError()
                .body(CalculationResponse.builder()
                        .error("Unexpected error: " + ex.getMessage())
                        .build());
    }

}
