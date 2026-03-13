package com.eros.wit.rest;

import com.eros.wit.rest.controller.CalculatorController;
import com.eros.wit.rest.dto.CalculationResponse;
import com.eros.wit.rest.service.KafkaProducerService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;

@WebMvcTest(CalculatorController.class)
@DisplayName("CalculatorController Unit Tests")
class CalculatorControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private KafkaProducerService kafkaProducerService;

    @Test
    @DisplayName("GET /sum?a=1&b=2 returns 200 with result=3")
    void sum_returnsCorrectResult() throws Exception {
        when(kafkaProducerService.sendAndReceive(any()))
                .thenReturn(CalculationResponse.builder().result(new BigDecimal("3")).build());

        mockMvc.perform(get("/sum").param("a", "1").param("b", "2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(3));
    }

    @Test
    @DisplayName("GET /sum missing param returns 400")
    void sum_missingParam_returns400() throws Exception {
        mockMvc.perform(get("/sum").param("a", "1")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /sum invalid param type returns 400")
    void sum_invalidParamType_returns400() throws Exception {
        mockMvc.perform(get("/sum").param("a", "abc").param("b", "2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("GET /sum response includes X-Request-ID header")
    void sum_responseContainsRequestIdHeader() throws Exception {
        when(kafkaProducerService.sendAndReceive(any()))
                .thenReturn(CalculationResponse.builder().result(new BigDecimal("3")).build());

        mockMvc.perform(get("/sum").param("a", "1").param("b", "2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().exists("X-Request-ID"));
    }

    @Test
    @DisplayName("GET /subtraction?a=10&b=3 returns 200 with result=7")
    void subtraction_returnsCorrectResult() throws Exception {
        when(kafkaProducerService.sendAndReceive(any()))
                .thenReturn(CalculationResponse.builder().result(new BigDecimal("7")).build());

        mockMvc.perform(get("/subtraction").param("a", "10").param("b", "3")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(7));
    }

    @Test
    @DisplayName("GET /multiplication?a=4&b=5 returns 200 with result=20")
    void multiplication_returnsCorrectResult() throws Exception {
        when(kafkaProducerService.sendAndReceive(any()))
                .thenReturn(CalculationResponse.builder().result(new BigDecimal("20")).build());

        mockMvc.perform(get("/multiplication").param("a", "4").param("b", "5")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(20));
    }

    @Test
    @DisplayName("GET /division?a=10&b=2 returns 200 with result=5")
    void division_returnsCorrectResult() throws Exception {
        when(kafkaProducerService.sendAndReceive(any()))
                .thenReturn(CalculationResponse.builder().result(new BigDecimal("5")).build());

        mockMvc.perform(get("/division").param("a", "10").param("b", "2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.result").value(5));
    }

    @Test
    @DisplayName("GET /division by zero returns 400 with error message")
    void division_byZero_returns400() throws Exception {
        when(kafkaProducerService.sendAndReceive(any()))
                .thenReturn(CalculationResponse.builder()
                        .error("Division by zero is not allowed").build());

        mockMvc.perform(get("/division").param("a", "10").param("b", "0")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Division by zero is not allowed"));
    }

    @Test
    @DisplayName("GET /division kafka error returns 500")
    void division_kafkaError_returns500() throws Exception {
        when(kafkaProducerService.sendAndReceive(any()))
                .thenThrow(new RuntimeException("Kafka timeout"));

        mockMvc.perform(get("/division").param("a", "10").param("b", "2")
                        .accept(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.error").exists());
    }
}
