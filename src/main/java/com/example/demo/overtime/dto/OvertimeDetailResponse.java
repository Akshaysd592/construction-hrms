package com.example.demo.overtime.dto;
import com.example.demo.common.enums.SettlementStatus;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class OvertimeDetailResponse {

    private LocalDate overtimeDate;

    private BigDecimal overtimeHours;

    private BigDecimal amount;

    private SettlementStatus settlementStatus;
}