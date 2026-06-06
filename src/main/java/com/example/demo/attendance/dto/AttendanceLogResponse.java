package com.example.demo.attendance.dto;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class AttendanceLogResponse {

    private Long attendanceId;

    private Long workerId;

    private String workerName;

    private String siteName;

    private LocalDateTime clockInTime;

    private LocalDateTime clockOutTime;

    private BigDecimal totalHoursWorked;

    private BigDecimal overtimeHours;

    private Boolean flagged;
}