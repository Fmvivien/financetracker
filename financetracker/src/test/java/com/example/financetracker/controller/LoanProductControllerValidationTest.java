package com.example.financetracker.controller;

import com.example.financetracker.exception.GlobalExceptionHandler;
import com.example.financetracker.service.LoanProductService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class LoanProductControllerValidationTest {

    @Mock
    private LoanProductService service;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
        mockMvc = MockMvcBuilders.standaloneSetup(new LoanProductController(service))
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void testRecommend_MissingExistingDebt_Returns400WithFieldError() throws Exception {
        // GIVEN: a kérésből hiányzik az existingDebt
        String json = """
                {
                  "companyName": "Teszt Kft.",
                  "annualRevenue": 500000000,
                  "ebitda": 100000000,
                  "requestedAmount": 200000000,
                  "preferredCreditType": "Forgóeszközhitel",
                  "yearsInOperation": 3
                }
                """;

        // WHEN + THEN
        mockMvc.perform(post("/api/loans/recommend")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("Validation failed"))
                .andExpect(jsonPath("$.fieldErrors.existingDebt").exists());

        verify(service, never()).recommendLoanProducts(any());
    }

    @Test
    void testCreateProduct_InvalidFields_Returns400WithFieldErrors() throws Exception {
        // GIVEN: üres név, negatív összeg, üres hiteltípus
        String json = """
                {
                  "name": "",
                  "maxAmount": -5,
                  "creditType": ""
                }
                """;

        // WHEN + THEN
        mockMvc.perform(post("/api/loans")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.name").exists())
                .andExpect(jsonPath("$.fieldErrors.maxAmount").exists())
                .andExpect(jsonPath("$.fieldErrors.creditType").exists());

        verify(service, never()).createProduct(any());
    }
}