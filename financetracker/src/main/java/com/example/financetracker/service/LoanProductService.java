package com.example.financetracker.service;

import com.example.financetracker.dto.CompanyProfileDTO;
import com.example.financetracker.dto.LoanProductDTO;
import com.example.financetracker.dto.LoanRecommendationDTO;
import com.example.financetracker.model.LoanProduct;
import com.example.financetracker.repository.LoanProductRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class LoanProductService {

    private final LoanProductRepository repository;

    public LoanProductService(LoanProductRepository repository) {
        this.repository = repository;
    }

    public List<LoanProductDTO> getAllProducts() {
        return repository.findAll().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    public LoanProductDTO createProduct(LoanProductDTO dto) {
        LoanProduct product = new LoanProduct();
        product.setName(dto.getName());
        product.setMaxAmount(dto.getMaxAmount());
        product.setCreditType(dto.getCreditType());

        if (dto.getLastUpdated() == null) {
            product.setLastUpdated(LocalDate.now());
        } else {
            product.setLastUpdated(dto.getLastUpdated());
        }

        LoanProduct savedProduct = repository.save(product);
        return convertToDTO(savedProduct);
    }

    public List<LoanProductDTO> getHighAmountLoans(BigDecimal limit) {
        return repository.findAll().stream()
                .filter(loan -> loan.getMaxAmount() != null && loan.getMaxAmount().compareTo(limit) >= 0)
                .map(this::convertToDTO)
                .toList();
    }

    private LoanProductDTO convertToDTO(LoanProduct product) {
        return new LoanProductDTO(
                product.getId(),
                product.getName(),
                product.getMaxAmount(),
                product.getCreditType(),
                product.getLastUpdated()
        );
    }
    public LoanRecommendationDTO recommendLoanProducts(CompanyProfileDTO profile) {
        if (profile.getYearsInOperation() < 1) {
            return new LoanRecommendationDTO(
                    false,
                    "Elutasítva: A vállalkozás még nem rendelkezik legalább 1 lezárt üzleti évvel.",
                    BigDecimal.ZERO,
                    List.of()
            );
        }

        if (profile.getEbitda() == null || profile.getEbitda().compareTo(BigDecimal.ZERO) <= 0) {
            return new LoanRecommendationDTO(
                    false,
                    "Elutasítva: Negatív vagy nulla EBITDA mellett a hitel visszafizetése nem biztosított.",
                    BigDecimal.ZERO,
                    List.of()
            );
        }

        BigDecimal maxDebtCapacity = profile.getEbitda().multiply(new BigDecimal("3.5"));
        BigDecimal availableCreditLimit = maxDebtCapacity.subtract(profile.getExistingDebt());

        if (availableCreditLimit.compareTo(BigDecimal.ZERO) <= 0) {
            return new LoanRecommendationDTO(
                    false,
                    "Elutasítva: A cég eladósodottsága elérte a maximális (3,5x EBITDA) kockázati limitet.",
                    BigDecimal.ZERO,
                    List.of()
            );
        }

        BigDecimal approvedAmount = profile.getRequestedAmount().min(availableCreditLimit);

        List<LoanProductDTO> matchingProducts = repository.findAll().stream()
                .filter(product -> product.getCreditType().equalsIgnoreCase(profile.getPreferredCreditType()))
                .filter(product -> product.getMaxAmount().compareTo(approvedAmount) >= 0)
                .map(this::convertToDTO)
                .toList();

        if (matchingProducts.isEmpty()) {
            return new LoanRecommendationDTO(
                    true,
                    "A cég hitelképes (" + approvedAmount + " Ft erejéig), de a kért hitelcélra nincs ekkora keretösszegű termék a kínálatban.",
                    approvedAmount,
                    List.of()
            );
        }

        String message = approvedAmount.compareTo(profile.getRequestedAmount()) < 0
                ? "Részlegesen jóváhagyva: A kockázati limit alapján az igényelt összeg helyett maximum " + approvedAmount + " Ft ajánlható."
                : "Teljes összegben előminősítve: Az alábbi vállalati hiteltermékek elérhetők.";

        return new LoanRecommendationDTO(true, message, approvedAmount, matchingProducts);
    }
}
