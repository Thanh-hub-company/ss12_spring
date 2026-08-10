package com.example.demo.controller;

import com.example.demo.dto.request.InventoryTransactionRequest;
import com.example.demo.dto.request.SupplyCreateRequest;
import com.example.demo.dto.request.SupplyUpdateRequest;
import com.example.demo.dto.response.ApiResponse;
import com.example.demo.dto.response.DailyExportStatResponse;
import com.example.demo.dto.response.SupplyResponse;
import com.example.demo.dto.response.TopExportResponse;
import com.example.demo.service.SupplyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/supplies")
@RequiredArgsConstructor
public class SupplyController {

    private final SupplyService supplyService;

    @PostMapping
    public ResponseEntity<ApiResponse<SupplyResponse>> createSupply(@Valid @RequestBody SupplyCreateRequest request) {
        SupplyResponse data = supplyService.createSupply(request);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(HttpStatus.CREATED.value(), "Thêm mới vật tư thành công", data));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<SupplyResponse>> updateSupply(
            @PathVariable Long id,
            @RequestBody SupplyUpdateRequest request) {
        SupplyResponse data = supplyService.updateSupply(id, request);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Cập nhật vật tư thành công", data));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSupply(@PathVariable Long id) {
        supplyService.deleteSupply(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<SupplyResponse>>> getAllActiveSupplies() {
        List<SupplyResponse> data = supplyService.getAllActiveSupplies();
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Lấy danh sách vật tư thành công", data));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<SupplyResponse>>> searchSuppliesByName(@RequestParam("name") String name) {
        List<SupplyResponse> data = supplyService.searchSuppliesByName(name);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Tìm kiếm vật tư thành công", data));
    }

    @PatchMapping("/{id}/export")
    public ResponseEntity<ApiResponse<SupplyResponse>> exportSupply(
            @PathVariable Long id,
            @Valid @RequestBody InventoryTransactionRequest request) {
        SupplyResponse data = supplyService.exportSupply(id, request);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Xuất kho thành công", data));
    }

    @PatchMapping("/{id}/import")
    public ResponseEntity<ApiResponse<SupplyResponse>> importSupply(
            @PathVariable Long id,
            @Valid @RequestBody InventoryTransactionRequest request) {
        SupplyResponse data = supplyService.importSupply(id, request);
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Nhập kho thành công", data));
    }

    @GetMapping("/statistics/daily-export")
    public ResponseEntity<ApiResponse<List<DailyExportStatResponse>>> getDailyExportStatistics() {
        List<DailyExportStatResponse> data = supplyService.getDailyExportStatistics();
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Thống kê xuất kho trong ngày thành công", data));
    }

    @GetMapping("/statistics/top-export")
    public ResponseEntity<ApiResponse<TopExportResponse>> getTopExportedSupply() {
        TopExportResponse data = supplyService.getTopExportedSupply();
        return ResponseEntity.ok(ApiResponse.success(HttpStatus.OK.value(), "Lấy vật tư xuất kho nhiều nhất thành công", data));
    }
}
