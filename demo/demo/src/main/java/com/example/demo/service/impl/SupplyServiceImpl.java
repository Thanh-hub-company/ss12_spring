package com.example.demo.service.impl;

import com.example.demo.dto.request.InventoryTransactionRequest;
import com.example.demo.dto.request.SupplyCreateRequest;
import com.example.demo.dto.request.SupplyUpdateRequest;
import com.example.demo.dto.response.DailyExportStatResponse;
import com.example.demo.dto.response.SupplyResponse;
import com.example.demo.dto.response.TopExportResponse;
import com.example.demo.entity.Supply;
import com.example.demo.entity.SupplyTransaction;
import com.example.demo.enums.TransactionType;
import com.example.demo.exception.BadRequestException;
import com.example.demo.exception.ResourceNotFoundException;
import com.example.demo.repository.SupplyRepository;
import com.example.demo.repository.SupplyTransactionRepository;
import com.example.demo.service.SupplyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class SupplyServiceImpl implements SupplyService {

    private static final Logger HISTORY_LOGGER = LoggerFactory.getLogger("HISTORY_LOGGER");

    private final SupplyRepository supplyRepository;
    private final SupplyTransactionRepository transactionRepository;

    @Override
    @Transactional
    public SupplyResponse createSupply(SupplyCreateRequest request) {
        if (request.getName() == null || request.getName().trim().isEmpty()) {
            throw new BadRequestException("Tên vật tư không được để trống");
        }

        Supply supply = Supply.builder()
                .name(request.getName().trim())
                .specification(request.getSpecification())
                .provider(request.getProvider())
                .quantity(0)
                .isDeleted(false)
                .build();

        Supply savedSupply = supplyRepository.save(supply);
        log.info("Đã tạo mới vật tư: {} với ID: {}", savedSupply.getName(), savedSupply.getId());

        return mapToResponse(savedSupply);
    }

    @Override
    @Transactional
    public SupplyResponse updateSupply(Long id, SupplyUpdateRequest request) {
        if (request.getId() != null || request.getQuantity() != null) {
            log.warn("Client cố tình gửi dữ liệu cấm (id hoặc quantity) khi cập nhật vật tư ID: {}", id);
            throw new BadRequestException("Không được phép thay đổi hoặc gửi 'id' và 'quantity' trong request body!");
        }

        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vật tư khả dụng với ID: " + id));

        if (request.getName() != null) supply.setName(request.getName());
        if (request.getSpecification() != null) supply.setSpecification(request.getSpecification());
        if (request.getProvider() != null) supply.setProvider(request.getProvider());

        Supply updatedSupply = supplyRepository.save(supply);
        return mapToResponse(updatedSupply);
    }

    @Override
    @Transactional
    public void deleteSupply(Long id) {
        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Vật tư không tồn tại hoặc đã bị xóa trước đó với ID: " + id));

        supply.setIsDeleted(true);
        supplyRepository.save(supply);
    }

    @Override
    public List<SupplyResponse> getAllActiveSupplies() {
        List<Supply> supplies = supplyRepository.findByIsDeletedFalse();
        log.debug("SQL Query executed. Số lượng bản ghi truy vấn được: {}", supplies.size());
        return supplies.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    public List<SupplyResponse> searchSuppliesByName(String name) {
        List<Supply> supplies = supplyRepository.searchByName(name);
        if (supplies.isEmpty()) {
            log.info("Không tìm thấy vật tư nào khớp với từ khóa: {}", name);
        }
        return supplies.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Override
    @Transactional
    public SupplyResponse exportSupply(Long id, InventoryTransactionRequest request) {
        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vật tư với ID: " + id));

        int amountToExport = request.getAmount();
        if (supply.getQuantity() < amountToExport) {
            log.error("Thất bại khi xuất kho ID {}: Yêu cầu {}, hiện có {}", id, amountToExport, supply.getQuantity());
            throw new BadRequestException("Số lượng tồn kho không đủ để xuất");
        }

        supply.setQuantity(supply.getQuantity() - amountToExport);
        Supply updatedSupply = supplyRepository.save(supply);

        SupplyTransaction transaction = SupplyTransaction.builder()
                .supply(supply)
                .type(TransactionType.EXPORT)
                .amount(amountToExport)
                .build();
        transactionRepository.save(transaction);

        return mapToResponse(updatedSupply);
    }

    @Override
    @Transactional
    public SupplyResponse importSupply(Long id, InventoryTransactionRequest request) {
        Supply supply = supplyRepository.findByIdAndIsDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy vật tư với ID: " + id));

        int oldQuantity = supply.getQuantity();
        int amountToImport = request.getAmount();

        supply.setQuantity(oldQuantity + amountToImport);
        Supply updatedSupply = supplyRepository.save(supply);

        SupplyTransaction transaction = SupplyTransaction.builder()
                .supply(supply)
                .type(TransactionType.IMPORT)
                .amount(amountToImport)
                .build();
        transactionRepository.save(transaction);

        HISTORY_LOGGER.info("Nhập kho ID {}, số lượng [+{}]], tồn cũ [{}]", id, amountToImport, oldQuantity);

        return mapToResponse(updatedSupply);
    }

    @Override
    public List<DailyExportStatResponse> getDailyExportStatistics() {
        log.info("Bắt đầu thực hiện thống kê vật tư xuất kho trong ngày.");
        long startTime = System.currentTimeMillis();

        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);

        List<DailyExportStatResponse> stats = transactionRepository.getDailyExportStatistics(startOfDay, endOfDay);

        long duration = System.currentTimeMillis() - startTime;
        log.info("Hoàn thành thống kê vật tư xuất kho trong ngày. Thời gian xử lý: {} ms", duration);

        return stats;
    }

    @Override
    public TopExportResponse getTopExportedSupply() {
        List<TopExportResponse> topSupplies = transactionRepository.findTopExportedSupplies();

        if (topSupplies.isEmpty()) {
            throw new ResourceNotFoundException("Chưa có dữ liệu giao dịch để thống kê");
        }

        return topSupplies.get(0);
    }

    private SupplyResponse mapToResponse(Supply supply) {
        return SupplyResponse.builder()
                .id(supply.getId())
                .name(supply.getName())
                .specification(supply.getSpecification())
                .provider(supply.getProvider())
                .quantity(supply.getQuantity())
                .isDeleted(supply.getIsDeleted())
                .build();
    }
}