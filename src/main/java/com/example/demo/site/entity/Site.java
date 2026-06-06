package com.example.demo.site.entity;

import com.example.demo.attendance.entity.AttendanceLog;
import lombok.*;

import javax.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "sites",
        indexes = {
                @Index(name = "idx_site_active", columnList = "active")
        }
)
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Site {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String siteName;

    @Column(nullable = false)
    private String location;

    @Column(nullable = false)
    private Boolean active = true;

    @OneToMany(
            mappedBy = "site",
            cascade = CascadeType.ALL
    )
    private List<AttendanceLog> attendanceLogs = new ArrayList<>();
}