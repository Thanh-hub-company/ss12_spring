package com.example.demo.repository;

import com.example.demo.dto.response.DailyExportStatResponse;
import com.example.demo.dto.response.TopExportResponse;
import com.example.demo.entity.SupplyTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SupplyTransactionRepository extends JpaRepository<SupplyTransaction, Long> {

    @Query("SELECT new com.example.demo.dto.response.DailyExportStatResponse(s.id, s.name, SUM(t.amount)) " +
            "FROM SupplyTransaction t JOIN t.supply s " +
            "WHERE t.type = 'EXPORT' AND t.createdAt >= :startDate AND t.createdAt <= :endDate " +
            "GROUP BY s.id, s.name")
    List<DailyExportStatResponse> getDailyExportStatistics(@Param("startDate") LocalDateTime startDate,
                                                           @Param("endDate") LocalDateTime endDate);

    @Query("SELECT new com.example.demo.dto.response.TopExportResponse(s.id, s.name, SUM(t.amount)) " +
            "FROM SupplyTransaction t JOIN t.supply s " +
            "WHERE t.type = 'EXPORT' " +
            "GROUP BY s.id, s.name " +
            "ORDER BY SUM(t.amount) DESC")
    List<TopExportResponse> findTopExportedSupplies();
}
