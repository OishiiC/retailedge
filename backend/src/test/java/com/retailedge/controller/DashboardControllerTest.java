package com.retailedge.controller;

import com.retailedge.dto.response.KeyMetricsResponseDTO;
import com.retailedge.dto.response.SalesDataResponseDTO;
import com.retailedge.dto.response.TopProductResponseDTO;
import com.retailedge.service.DashboardService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(DashboardController.class)
public class DashboardControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DashboardService dashboardService;

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testGetKeyMetrics() throws Exception {
        KeyMetricsResponseDTO metrics = new KeyMetricsResponseDTO();
        metrics.setTotalRevenue(new BigDecimal("1000.00"));
        metrics.setTotalOrders(50L);
        metrics.setNewCustomers(10L);

        when(dashboardService.getKeyMetrics()).thenReturn(metrics);

        mockMvc.perform(get("/api/dashboard/metrics")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalRevenue").value(1000.00))
                .andExpect(jsonPath("$.totalOrders").value(50));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testGetSalesData() throws Exception {
        SalesDataResponseDTO data = new SalesDataResponseDTO();
        data.setPeriod("Jan");
        data.setRevenue(new BigDecimal("500.00"));

        List<SalesDataResponseDTO> list = Arrays.asList(data);
        when(dashboardService.getSalesData(anyString())).thenReturn(list);

        mockMvc.perform(get("/api/dashboard/sales")
                .param("period", "monthly")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].period").value("Jan"));
    }

    @Test
    @WithMockUser(roles = "ADMIN")
    public void testGetTopProducts() throws Exception {
        TopProductResponseDTO prod = new TopProductResponseDTO();
        prod.setProductId("P001");
        prod.setProductName("Top Item");
        prod.setUnitsSold(100L);

        List<TopProductResponseDTO> list = Arrays.asList(prod);

        when(dashboardService.getTopProducts()).thenReturn(list);

        mockMvc.perform(get("/api/dashboard/top-products")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].productName").value("Top Item"));
    }
}
