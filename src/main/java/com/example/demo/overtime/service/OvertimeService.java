package com.example.demo.overtime.service;

import com.example.demo.overtime.dto.OvertimeSummaryResponse;
import com.example.demo.overtime.dto.SettlementResponse;

import java.time.YearMonth;

public interface OvertimeService {

    OvertimeSummaryResponse getSummary(
            Long workerId,
            YearMonth month
    );

    SettlementResponse settleOvertime(
            Long workerId,
            YearMonth month
    );
}
