package com.pruebatecnica.btgpactual.controller;

import com.pruebatecnica.btgpactual.config.TestSecurityConfig;
import com.pruebatecnica.btgpactual.dto.response.FundResponse;
import com.pruebatecnica.btgpactual.service.FundService;

import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(FundController.class)
@Import(TestSecurityConfig.class)
class FundControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private FundService fundService;

    @Test
    void should_return200_when_listingFunds() throws Exception {
        // Arrange
        FundResponse fund1 = new FundResponse("1", "FPV_BTG_PACTUAL_RECAUDADORA",
                new BigDecimal("75000"), "FPV");
        FundResponse fund2 = new FundResponse("3", "DEUDAPRIVADA",
                new BigDecimal("50000"), "FIC");

        when(fundService.getAllFunds()).thenReturn(List.of(fund1, fund2));

        // Act & Assert
        mockMvc.perform(get("/api/funds")
                        .with(user("client-001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].fundId").value("1"))
                .andExpect(jsonPath("$[0].name").value("FPV_BTG_PACTUAL_RECAUDADORA"))
                .andExpect(jsonPath("$[0].minimumAmount").value(75000))
                .andExpect(jsonPath("$[0].category").value("FPV"))
                .andExpect(jsonPath("$[1].fundId").value("3"))
                .andExpect(jsonPath("$[1].name").value("DEUDAPRIVADA"));
    }

    @Test
    void should_returnEmptyList_when_noFundsAvailable() throws Exception {
        // Arrange
        when(fundService.getAllFunds()).thenReturn(List.of());

        // Act & Assert
        mockMvc.perform(get("/api/funds")
                        .with(user("client-001")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    void should_return401_when_notAuthenticated() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/api/funds"))
                .andExpect(status().isUnauthorized());
    }
}
