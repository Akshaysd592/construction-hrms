package com.example.demo.attendance.entity;

import com.example.demo.site.entity.Site;
import com.example.demo.worker.entity.Worker;
import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(
        name = "attendance_logs",
        indexes = {
                @Index(name = "idx_attendance_worker", columnList = "worker_id"),
                @Index(name = "idx_attendance_site", columnList = "site_id"),
                @Index(name = "idx_attendance_clockin", columnList = "clock_in_time"),
                @Index(name = "idx_attendance_clockout", columnList = "clock_out_time")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AttendanceLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "worker_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_attendance_worker")
    )
    private Worker worker;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(
            name = "site_id",
            nullable = false,
            foreignKey = @ForeignKey(name = "fk_attendance_site")
    )
    private Site site;

    @Column(name = "clock_in_time", nullable = false)
    private LocalDateTime clockInTime;

    @Column(name = "clock_out_time")
    private LocalDateTime clockOutTime;

    @Column(
            name = "total_hours_worked",
            precision = 5,
            scale = 2
    )
    private BigDecimal totalHoursWorked;

    @Column(
            name = "overtime_hours",
            precision = 5,
            scale = 2
    )
    private BigDecimal overtimeHours;

    @Column(nullable = false)
    private Boolean flagged = false;
}