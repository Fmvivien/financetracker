package com.example.financetracker.controller;

import com.example.financetracker.dto.CompanyProfileDTO;
import com.example.financetracker.dto.LoanProductDTO;
import com.example.financetracker.dto.LoanRecommendationDTO;
import com.example.financetracker.service.LoanProductService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/loans")
@CrossOrigin(origins = "*")

public class LoanProductController {

    private final LoanProductService service;

    public LoanProductController(LoanProductService service) {
        this.service = service;
    }

    @GetMapping
    public List<LoanProductDTO> getAllProducts() {
        return service.getAllProducts();
    }

    @PostMapping
    public LoanProductDTO createProduct(@Valid @RequestBody LoanProductDTO newProductDTO) {
        return service.createProduct(newProductDTO);
    }

    @GetMapping("/szures")
    public List<LoanProductDTO> getHighAmountLoans(@RequestParam BigDecimal limit) {
        return service.getHighAmountLoans(limit);
    }
    @PostMapping("/recommend")
    public ResponseEntity<LoanRecommendationDTO> recommendProducts(@Valid @RequestBody CompanyProfileDTO profile) {
        LoanRecommendationDTO recommendation = service.recommendLoanProducts(profile);
        return ResponseEntity.ok(recommendation);
    }
}