package com.example.demo.overtime.repository;

import com.example.demo.common.enums.SettlementStatus;
import com.example.demo.overtime.entity.OvertimeEntry;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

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
}