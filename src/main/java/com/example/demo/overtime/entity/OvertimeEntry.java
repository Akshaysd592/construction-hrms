package com.example.demo.overtime.entity;

import com.example.demo.attendance.entity.AttendanceLog;
import com.example.demo.common.enums.SettlementStatus;
import com.example.demo.worker.entity.Worker;
import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(
        name = "overtime_entries",
        indexes = {
                @Index(name = "idx_overtime_worker", columnList = "worker_id"),
                @Index(name = "idx_overtime_date", columnList = "overtime_date"),
                @Index(name = "idx_overtime_status", columnList = "settlement_status")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OvertimeEntry {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "worker_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_overtime_worker")
    )
    private Worker worker;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "attendance_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_overtime_attendance")
    )
    private AttendanceLog attendanceLog;

    @Column(name = "overtime_date", nullable = false)
    private LocalDate overtimeDate;

    @Column(
            name = "overtime_hours",
            nullable = false,
            precision = 5,
            scale = 2
    )
    private BigDecimal overtimeHours;

    @Column(
            name = "overtime_rate_applied",
            nullable = false,
            precision = 10,
            scale = 2
    )
    private BigDecimal overtimeRateApplied;

    @Column(
            nullable = false,
            precision = 12,
            scale = 2
    )
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(
            name = "settlement_status",
            nullable = false
    )
    private SettlementStatus settlementStatus;
}