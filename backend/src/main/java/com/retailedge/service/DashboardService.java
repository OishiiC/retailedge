package com.retailedge.service;

import com.retailedge.dto.response.KeyMetricsResponseDTO;
import com.retailedge.dto.response.SalesDataResponseDTO;
import com.retailedge.dto.response.TopProductResponseDTO;
import java.util.List;

public interface DashboardService {
    KeyMetricsResponseDTO getKeyMetrics();

    List<SalesDataResponseDTO> getSalesData(String period);

    List<TopProductResponseDTO> getTopProducts();
}
