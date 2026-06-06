package com.example.demo.overtime.dto;

import com.example.demo.common.enums.SettlementStatus;
import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OvertimeSummaryResponse {

    private Long workerId;

    private String workerName;

    private String month;

    private BigDecimal totalOvertimeHours;

    private BigDecimal totalPayoutAmount;

    private SettlementStatus settlementStatus;

    private List<OvertimeDetailResponse> entries;
}
