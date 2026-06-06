package com.example.demo.overtime.service;

import com.example.demo.common.enums.SettlementStatus;
import com.example.demo.common.exception.ConflictException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.overtime.dto.OvertimeDetailResponse;
import com.example.demo.overtime.dto.OvertimeSummaryResponse;
import com.example.demo.overtime.dto.SettlementResponse;
import com.example.demo.overtime.entity.OvertimeEntry;
import com.example.demo.overtime.repository.OvertimeRepository;
import com.example.demo.worker.entity.Worker;
import com.example.demo.worker.repository.WorkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OvertimeServiceImpl
        implements OvertimeService {

    private final WorkerRepository workerRepository;
    private final OvertimeRepository overtimeRepository;

    @Override
    public OvertimeSummaryResponse getSummary(
            Long workerId,
            YearMonth month
    ) {

        Worker worker =
                workerRepository.findById(workerId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "Worker not found"
                                ));

        LocalDate start =
                month.atDay(1);

        LocalDate end =
                month.atEndOfMonth();

        List<OvertimeEntry> entries =
                overtimeRepository
                        .findByWorkerIdAndOvertimeDateBetween(
                                workerId,
                                start,
                                end
                        );

        BigDecimal totalHours =
                entries.stream()
                        .map(OvertimeEntry::getOvertimeHours)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        BigDecimal totalAmount =
                entries.stream()
                        .map(OvertimeEntry::getAmount)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );

        SettlementStatus status =
                entries.stream()
                        .allMatch(e ->
                                e.getSettlementStatus()
                                        == SettlementStatus.SETTLED)
                        ? SettlementStatus.SETTLED
                        : SettlementStatus.PENDING;

        return OvertimeSummaryResponse.builder()
                .workerId(worker.getId())
                .workerName(worker.getName())
                .month(month.toString())
                .totalOvertimeHours(totalHours)
                .totalPayoutAmount(totalAmount)
                .settlementStatus(status)
                .entries(
                        entries.stream()
                                .map(this::mapToDetail)
                                .toList()
                )
                .build();
    }

    @Override
    public SettlementResponse settleOvertime(Long workerId, YearMonth month) {
        if (month.equals(YearMonth.now())) {
            throw new ConflictException(
                    "Current month cannot be settled"
            );
        }
        LocalDate start = month.atDay(1);
        LocalDate end = month.atEndOfMonth();

        List<OvertimeEntry> entries =
                overtimeRepository
                        .findByWorkerIdAndOvertimeDateBetween(
                                workerId,
                                start,
                                end
                        );
        boolean alreadySettled =
                entries.stream()
                        .allMatch(e ->
                                e.getSettlementStatus()
                                        == SettlementStatus.SETTLED);

        if (alreadySettled) {
            throw new ConflictException(
                    "Overtime already settled"
            );
        }
        BigDecimal totalAmount =
                entries.stream()
                        .map(OvertimeEntry::getAmount)
                        .reduce(
                                BigDecimal.ZERO,
                                BigDecimal::add
                        );
        entries.forEach(entry ->
                entry.setSettlementStatus(
                        SettlementStatus.SETTLED
                ));

        overtimeRepository.saveAll(entries);

        return SettlementResponse.builder()
                .workerId(workerId)
                .month(month.toString())
                .settledAmount(totalAmount)
                .entriesSettled(entries.size())
                .status(SettlementStatus.SETTLED)
                .build();
    }

    private OvertimeDetailResponse mapToDetail(
            OvertimeEntry entry
    ) {

        return OvertimeDetailResponse.builder()
                .overtimeDate(entry.getOvertimeDate())
                .overtimeHours(entry.getOvertimeHours())
                .amount(entry.getAmount())
                .settlementStatus(
                        entry.getSettlementStatus()
                )
                .build();
    }
}