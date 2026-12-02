package com.example.financetracker.dto;

import java.math.BigDecimal;
import java.util.List;

public class LoanRecommendationDTO {
    private boolean eligible;
    private String decisionReason;
    private BigDecimal maxEligibleAmount;
    private List<LoanProductDTO> recommendedProducts;

    public LoanRecommendationDTO(boolean eligible, String decisionReason,
                                 BigDecimal maxEligibleAmount, List<LoanProductDTO> recommendedProducts) {
        this.eligible = eligible;
        this.decisionReason = decisionReason;
        this.maxEligibleAmount = maxEligibleAmount;
        this.recommendedProducts = recommendedProducts;
    }

    public boolean isEligible() { return eligible; }
    public String getDecisionReason() { return decisionReason; }
    public BigDecimal getMaxEligibleAmount() { return maxEligibleAmount; }
    public List<LoanProductDTO> getRecommendedProducts() { return recommendedProducts; }
}