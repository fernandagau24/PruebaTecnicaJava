package com.pruebatecnica.btgpactual.service;

import com.pruebatecnica.btgpactual.dto.response.FundResponse;
import com.pruebatecnica.btgpactual.model.Fund;
import com.pruebatecnica.btgpactual.repository.FundRepository;
import com.pruebatecnica.btgpactual.service.impl.FundServiceImpl;
import com.pruebatecnica.btgpactual.testdatabuilder.FundTestDataBuilder;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class FundServiceTest {

    @Mock
    private FundRepository fundRepository;

    @InjectMocks
    private FundServiceImpl fundService;

    @Test
    void should_returnAllFunds_when_fundsExist() {
        // Arrange
        Fund fund1 = new FundTestDataBuilder()
                .withId("1")
                .withName("FPV_BTG_PACTUAL_RECAUDADORA")
                .withMinimumAmount(new BigDecimal("75000"))
                .withCategory("FPV")
                .build();

        Fund fund2 = new FundTestDataBuilder()
                .withId("3")
                .withName("DEUDAPRIVADA")
                .withMinimumAmount(new BigDecimal("50000"))
                .withCategory("FIC")
                .build();

        when(fundRepository.findAll()).thenReturn(List.of(fund1, fund2));

        // Act
        List<FundResponse> result = fundService.getAllFunds();

        // Assert
        assertEquals(2, result.size());
        assertEquals("FPV_BTG_PACTUAL_RECAUDADORA", result.get(0).name());
        assertEquals("FPV", result.get(0).category());
        assertEquals("DEUDAPRIVADA", result.get(1).name());
        assertEquals("FIC", result.get(1).category());
    }

    @Test
    void should_returnEmptyList_when_noFundsExist() {
        // Arrange
        when(fundRepository.findAll()).thenReturn(List.of());

        // Act
        List<FundResponse> result = fundService.getAllFunds();

        // Assert
        assertTrue(result.isEmpty());
    }

    @Test
    void should_returnAllFiveFunds_when_allFundsSeeded() {
        // Arrange
        List<Fund> allFunds = List.of(
                new FundTestDataBuilder().withId("1").withName("FPV_BTG_PACTUAL_RECAUDADORA")
                        .withMinimumAmount(new BigDecimal("75000")).withCategory("FPV").build(),
                new FundTestDataBuilder().withId("2").withName("FPV_BTG_PACTUAL_ECOPETROL")
                        .withMinimumAmount(new BigDecimal("125000")).withCategory("FPV").build(),
                new FundTestDataBuilder().withId("3").withName("DEUDAPRIVADA")
                        .withMinimumAmount(new BigDecimal("50000")).withCategory("FIC").build(),
                new FundTestDataBuilder().withId("4").withName("FDO-ACCIONES")
                        .withMinimumAmount(new BigDecimal("250000")).withCategory("FIC").build(),
                new FundTestDataBuilder().withId("5").withName("FPV_BTG_PACTUAL_DINAMICA")
                        .withMinimumAmount(new BigDecimal("100000")).withCategory("FPV").build()
        );

        when(fundRepository.findAll()).thenReturn(allFunds);

        // Act
        List<FundResponse> result = fundService.getAllFunds();

        // Assert
        assertEquals(5, result.size());
    }
}
