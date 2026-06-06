package com.example.demo.overtime.dto;

import com.example.demo.common.enums.SettlementStatus;
import lombok.*;

import java.math.BigDecimal;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class SettlementResponse {

    private Long workerId;

    private String month;

    private BigDecimal settledAmount;

    private Integer entriesSettled;

    private SettlementStatus status;
}