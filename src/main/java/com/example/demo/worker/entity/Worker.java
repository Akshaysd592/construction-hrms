package com.example.demo.worker.entity;

import com.example.demo.attendance.entity.AttendanceLog;
import com.example.demo.common.enums.Designation;
import lombok.*;

import javax.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "workers",
        indexes = {
                @Index(name = "idx_worker_phone", columnList = "phone"),
                @Index(name = "idx_worker_active", columnList = "active")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Worker {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false, unique = true, length = 15)
    private String phone;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Designation designation;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal dailyWageRate;

    @Column(nullable = false)
    private Boolean active = true;


    @OneToMany(
            mappedBy = "worker",
            cascade = CascadeType.ALL
    )
    private List<AttendanceLog> attendanceLogs = new ArrayList<>();
}