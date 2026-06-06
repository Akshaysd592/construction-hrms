package com.example.demo.overtime.repository;

import com.example.demo.common.enums.SettlementStatus;
import com.example.demo.overtime.entity.OvertimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface OvertimeRepository
        extends JpaRepository<OvertimeEntry, Long> {

    List<OvertimeEntry> findByWorkerId(Long workerId);

    List<OvertimeEntry> findByWorkerIdAndSettlementStatus(
            Long workerId,
            SettlementStatus settlementStatus
    );

    List<OvertimeEntry> findByWorkerIdAndOvertimeDateBetween(
            Long workerId,
            LocalDate startDate,
            LocalDate endDate
    );

    @Query("""
       SELECT COALESCE(SUM(o.overtimeHours),0)
       FROM OvertimeEntry o
       WHERE o.worker.id = :workerId
       AND o.overtimeDate BETWEEN :startDate AND :endDate
       """)
    BigDecimal getMonthlyOvertimeHours(
            Long workerId,
            LocalDate startDate,
            LocalDate endDate
    );


    boolean existsByWorkerIdAndOvertimeDateBetweenAndSettlementStatus(
            Long workerId,
            LocalDate startDate,
            LocalDate endDate,
            SettlementStatus settlementStatus
    );

}