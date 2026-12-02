package com.example.financetracker.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;

import java.math.BigDecimal;

public class CompanyProfileDTO {

    @NotBlank
    private String companyName;

    private BigDecimal annualRevenue;

    @NotNull
    private BigDecimal ebitda;

    @NotNull
    @PositiveOrZero
    private BigDecimal existingDebt;

    @NotNull
    @Positive
    private BigDecimal requestedAmount;

    @NotBlank
    private String preferredCreditType;

    @NotNull
    @PositiveOrZero
    private Integer yearsInOperation;

    public CompanyProfileDTO() {}

    public CompanyProfileDTO(String companyName, BigDecimal annualRevenue, BigDecimal ebitda,
                             BigDecimal existingDebt, BigDecimal requestedAmount,
                             String preferredCreditType, Integer yearsInOperation) {
        this.companyName = companyName;
        this.annualRevenue = annualRevenue;
        this.ebitda = ebitda;
        this.existingDebt = existingDebt;
        this.requestedAmount = requestedAmount;
        this.preferredCreditType = preferredCreditType;
        this.yearsInOperation = yearsInOperation;
    }

    public String getCompanyName() { return companyName; }
    public void setCompanyName(String companyName) { this.companyName = companyName; }

    public BigDecimal getAnnualRevenue() { return annualRevenue; }
    public void setAnnualRevenue(BigDecimal annualRevenue) { this.annualRevenue = annualRevenue; }

    public BigDecimal getEbitda() { return ebitda; }
    public void setEbitda(BigDecimal ebitda) { this.ebitda = ebitda; }

    public BigDecimal getExistingDebt() { return existingDebt; }
    public void setExistingDebt(BigDecimal existingDebt) { this.existingDebt = existingDebt; }

    public BigDecimal getRequestedAmount() { return requestedAmount; }
    public void setRequestedAmount(BigDecimal requestedAmount) { this.requestedAmount = requestedAmount; }

    public String getPreferredCreditType() { return preferredCreditType; }
    public void setPreferredCreditType(String preferredCreditType) { this.preferredCreditType = preferredCreditType; }

    public Integer getYearsInOperation() { return yearsInOperation; }
    public void setYearsInOperation(Integer yearsInOperation) { this.yearsInOperation = yearsInOperation; }
}