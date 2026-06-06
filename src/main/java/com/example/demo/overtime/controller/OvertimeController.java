package com.example.demo.overtime.controller;

import com.example.demo.overtime.dto.OvertimeSummaryResponse;
import com.example.demo.overtime.dto.SettlementResponse;
import com.example.demo.overtime.service.OvertimeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.YearMonth;

@RestController
@RequestMapping("/api/overtime")
@RequiredArgsConstructor
public class OvertimeController {

    private final OvertimeService overtimeService;

    @GetMapping("/summary/{workerId}")
    public ResponseEntity<OvertimeSummaryResponse>
    getSummary(

            @PathVariable Long workerId,

            @RequestParam String month
    ) {

        return ResponseEntity.ok(
                overtimeService.getSummary(
                        workerId,
                        YearMonth.parse(month)
                )
        );
    }

    @PostMapping("/settle/{workerId}")
    public ResponseEntity<SettlementResponse> settleOvertime(

            @PathVariable Long workerId,

            @RequestParam String month
    ) {

        return ResponseEntity.ok(
                overtimeService.settleOvertime(
                        workerId,
                        YearMonth.parse(month)
                )
        );
    }
}