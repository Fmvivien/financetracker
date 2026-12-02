package com.example.financetracker.service;

import com.example.financetracker.dto.CompanyProfileDTO;
import com.example.financetracker.dto.LoanProductDTO;
import com.example.financetracker.dto.LoanRecommendationDTO;
import com.example.financetracker.model.LoanProduct;
import com.example.financetracker.repository.LoanProductRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoanProductServiceTest {

    @Mock
    private LoanProductRepository repository;

    @InjectMocks
    private LoanProductService service;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testGetHighAmountLoans_FiltersCorrectly() {
        // GIVEN
        LoanProduct olcsoHitel = new LoanProduct("Olcsó Hitel", new BigDecimal("5000000.00"), "Beruházás", LocalDate.now());
        LoanProduct dragaHitel = new LoanProduct("Drága Hitel", new BigDecimal("25000000.00"), "Forgóeszköz", LocalDate.now());
        when(repository.findAll()).thenReturn(Arrays.asList(olcsoHitel, dragaHitel));

        // WHEN
        List<LoanProductDTO> eredmeny = service.getHighAmountLoans(new BigDecimal("10000000.00"));

        // THEN
        assertEquals(1, eredmeny.size(), "A listában pontosan 1 elemnek kellene lennie!");
        assertEquals("Drága Hitel", eredmeny.get(0).getName(), "A megmaradt hitelnek a 'Drága Hitel'-nek kell lennie!");
    }

    @Test
    void testGetHighAmountLoans_EdgeCase_LimitEqualsMaxAmount() {
        // GIVEN
        LoanProduct pontosanTizMillios = new LoanProduct("Széchenyi Hitel", new BigDecimal("10000000.00"), "Forgóeszköz", LocalDate.now());
        when(repository.findAll()).thenReturn(Arrays.asList(pontosanTizMillios));

        // WHEN
        List<LoanProductDTO> eredmeny = service.getHighAmountLoans(new BigDecimal("10000000.00"));

        // THEN
        assertEquals(1, eredmeny.size(), "Ha a limit megegyezik a hitelösszeggel, a listában 1 elemnek kell lennie!");
    }

    @Test
    void testGetHighAmountLoans_NoMatch() {
        // GIVEN
        LoanProduct hitel1 = new LoanProduct("Kis Hitel 1", new BigDecimal("500000.00"), "Lakossági", LocalDate.now());
        LoanProduct hitel2 = new LoanProduct("Kis Hitel 2", new BigDecimal("800000.00"), "Lakossági", LocalDate.now());
        when(repository.findAll()).thenReturn(Arrays.asList(hitel1, hitel2));

        // WHEN
        List<LoanProductDTO> eredmeny = service.getHighAmountLoans(new BigDecimal("5000000.00"));

        // THEN
        assertEquals(0, eredmeny.size(), "Olyan határértékre, amire nincs egyező termék, üres listát kell kapnunk!");
    }

    @Test
    void testCreateProduct_WhenDateIsNull_SetsCurrentDate() {
        // GIVEN
        LoanProductDTO bejovoDTO = new LoanProductDTO(null, "Próba", new BigDecimal("5000.00"), "Folyószámlahitel", null);

        LoanProduct mentettEntity = new LoanProduct("Próba", new BigDecimal("5000.00"), "Folyószámlahitel", LocalDate.now());
        mentettEntity.setId(1L);

        when(repository.save(any(LoanProduct.class))).thenReturn(mentettEntity);

        // WHEN
        LoanProductDTO eredmenyDTO = service.createProduct(bejovoDTO);

        // THEN
        assertNotNull(eredmenyDTO.getLastUpdated());
        assertEquals(LocalDate.now(), eredmenyDTO.getLastUpdated());
    }
    @Test
    void testCreateProduct_WhenDateIsProvided_KeepsprovidedDate() {
        // GIVEN
        LocalDate egyediDatum = LocalDate.of(2026, 11, 5);
        LoanProductDTO bejovoDTO = new LoanProductDTO(null, "Egyedi Dátumos Hitel", new BigDecimal("75000.00"), "Lakossági", egyediDatum);

        LoanProduct mentettEntity = new LoanProduct("Egyedi Dátumos Hitel", new BigDecimal("75000.00"), "Lakossági", egyediDatum);
        mentettEntity.setId(5L);

        when(repository.save(any(LoanProduct.class))).thenReturn(mentettEntity);

        // WHEN
        LoanProductDTO eredmenyDTO = service.createProduct(bejovoDTO);

        // THEN
        assertNotNull(eredmenyDTO.getLastUpdated());
        assertEquals(egyediDatum, eredmenyDTO.getLastUpdated(), "A megadott dátumot változatlanul meg kellene tartani!");
        verify(repository, times(1)).save(any(LoanProduct.class));
    }
    @Test
    void testGetAllProducts_ReturnsConvertedDtoList() {
        // GIVEN
        LoanProduct hitel1 = new LoanProduct("Hitel A", new BigDecimal("100000.00"), "Típus A", LocalDate.now());
        LoanProduct hitel2 = new LoanProduct("Hitel B", new BigDecimal("200000.00"), "Típus B", LocalDate.now());

        hitel1.setId(1L);
        hitel2.setId(2L);

        when(repository.findAll()).thenReturn(Arrays.asList(hitel1, hitel2));

        // WHEN
        List<LoanProductDTO> eredmeny = service.getAllProducts();

        // THEN
        assertEquals(2, eredmeny.size(), "Két hitelterméket kellene visszakapnunk.");

        assertEquals(1L, eredmeny.get(0).getId());
        assertEquals("Hitel A", eredmeny.get(0).getName());
        assertEquals(new BigDecimal("100000.00"), eredmeny.get(0).getMaxAmount());

        assertEquals(2L, eredmeny.get(1).getId());
        assertEquals("Hitel B", eredmeny.get(1).getName());

        verify(repository, times(1)).findAll();
    }
    private CompanyProfileDTO profile(String ebitda, String existingDebt, String requestedAmount,
                                      String creditType, int years) {
        return new CompanyProfileDTO("Teszt Kft.", new BigDecimal("500000000.00"),
                new BigDecimal(ebitda), new BigDecimal(existingDebt),
                new BigDecimal(requestedAmount), creditType, years);
    }

    @Test
    void testRecommend_RejectedWhenLessThanOneYearInOperation() {
        // GIVEN
        CompanyProfileDTO profile = profile("100000000.00", "0.00", "50000000.00", "Forgóeszközhitel", 0);

        // WHEN
        LoanRecommendationDTO result = service.recommendLoanProducts(profile);

        // THEN
        assertFalse(result.isEligible(), "1 év alatt nem lehet hitelképes!");
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getMaxEligibleAmount()));
        assertTrue(result.getRecommendedProducts().isEmpty());
        verify(repository, never()).findAll();
    }

    @Test
    void testRecommend_RejectedWhenEbitdaIsZero() {
        // GIVEN
        CompanyProfileDTO profile = profile("0.00", "0.00", "50000000.00", "Forgóeszközhitel", 3);

        // WHEN
        LoanRecommendationDTO result = service.recommendLoanProducts(profile);

        // THEN
        assertFalse(result.isEligible(), "Nulla EBITDA mellett nem lehet hitelképes!");
        assertTrue(result.getRecommendedProducts().isEmpty());
        verify(repository, never()).findAll();
    }

    @Test
    void testRecommend_RejectedWhenDebtReachesLimit() {
        // GIVEN: 100 000 000 x 3,5 = 350 000 000, ennyi a meglévő adósság is
        CompanyProfileDTO profile = profile("100000000.00", "350000000.00", "50000000.00", "Forgóeszközhitel", 3);

        // WHEN
        LoanRecommendationDTO result = service.recommendLoanProducts(profile);

        // THEN
        assertFalse(result.isEligible(), "Elfogyott a hitelkeret, el kell utasítani!");
        assertEquals(0, BigDecimal.ZERO.compareTo(result.getMaxEligibleAmount()));
        verify(repository, never()).findAll();
    }
    @Test
    void testRecommend_FullAmountApproved() {
        // GIVEN: keret = 100 000 000 x 3,5 - 50 000 000 = 300 000 000, kért: 200 000 000
        CompanyProfileDTO profile = profile("100000000.00", "50000000.00", "200000000.00", "Forgóeszközhitel", 3);
        LoanProduct termek = new LoanProduct("Forgóeszköz termék", new BigDecimal("250000000.00"), "Forgóeszközhitel", LocalDate.now());
        when(repository.findAll()).thenReturn(Arrays.asList(termek));

        // WHEN
        LoanRecommendationDTO result = service.recommendLoanProducts(profile);

        // THEN
        assertTrue(result.isEligible());
        assertEquals(0, new BigDecimal("200000000.00").compareTo(result.getMaxEligibleAmount()));
        assertEquals(1, result.getRecommendedProducts().size());
        assertEquals("Forgóeszköz termék", result.getRecommendedProducts().get(0).getName());
        assertTrue(result.getDecisionReason().startsWith("Teljes összegben"));
    }

    @Test
    void testRecommend_PartialAmountApproved() {
        // GIVEN: keret = 100 000 000 x 3,5 - 250 000 000 = 100 000 000, kért: 200 000 000
        CompanyProfileDTO profile = profile("100000000.00", "250000000.00", "200000000.00", "Forgóeszközhitel", 3);
        LoanProduct termek = new LoanProduct("Forgóeszköz termék", new BigDecimal("250000000.00"), "Forgóeszközhitel", LocalDate.now());
        when(repository.findAll()).thenReturn(Arrays.asList(termek));

        // WHEN
        LoanRecommendationDTO result = service.recommendLoanProducts(profile);

        // THEN
        assertTrue(result.isEligible());
        assertEquals(0, new BigDecimal("100000000.00").compareTo(result.getMaxEligibleAmount()));
        assertEquals(1, result.getRecommendedProducts().size());
        assertTrue(result.getDecisionReason().startsWith("Részlegesen jóváhagyva"));
    }

    @Test
    void testRecommend_EligibleButNoMatchingProduct() {
        // GIVEN: keret = 350 000 000, kért: 200 000 000, de nincs megfelelő hiteltípus vagy elég nagy keret
        CompanyProfileDTO profile = profile("100000000.00", "0.00", "200000000.00", "Forgóeszközhitel", 3);
        LoanProduct masikTipus = new LoanProduct("Beruházási termék", new BigDecimal("500000000.00"), "Beruházás", LocalDate.now());
        LoanProduct kicsiKeret = new LoanProduct("Kis forgóeszköz termék", new BigDecimal("100000000.00"), "Forgóeszközhitel", LocalDate.now());
        when(repository.findAll()).thenReturn(Arrays.asList(masikTipus, kicsiKeret));

        // WHEN
        LoanRecommendationDTO result = service.recommendLoanProducts(profile);

        // THEN
        assertTrue(result.isEligible());
        assertEquals(0, new BigDecimal("200000000.00").compareTo(result.getMaxEligibleAmount()));
        assertTrue(result.getRecommendedProducts().isEmpty());
        assertTrue(result.getDecisionReason().startsWith("A cég hitelképes"));
    }
}