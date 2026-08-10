package com.example.demo.service;

import com.example.demo.dto.request.InventoryTransactionRequest;
import com.example.demo.dto.request.SupplyCreateRequest;
import com.example.demo.dto.request.SupplyUpdateRequest;
import com.example.demo.dto.response.DailyExportStatResponse;
import com.example.demo.dto.response.SupplyResponse;
import com.example.demo.dto.response.TopExportResponse;

import java.util.List;

public interface SupplyService {
    SupplyResponse createSupply(SupplyCreateRequest request);
    SupplyResponse updateSupply(Long id, SupplyUpdateRequest request);
    void deleteSupply(Long id);
    List<SupplyResponse> getAllActiveSupplies();
    List<SupplyResponse> searchSuppliesByName(String name);
    SupplyResponse exportSupply(Long id, InventoryTransactionRequest request);
    SupplyResponse importSupply(Long id, InventoryTransactionRequest request);
    List<DailyExportStatResponse> getDailyExportStatistics();
    TopExportResponse getTopExportedSupply();
}
