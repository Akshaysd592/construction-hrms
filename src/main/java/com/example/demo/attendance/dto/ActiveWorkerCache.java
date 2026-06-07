package com.example.demo.attendance.dto;


import lombok.*;

import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ActiveWorkerCache implements Serializable {

    private static final long serialVersionUID = 1L;

    private Long workerId;

    private String workerName;

    private Long siteId;

    private String siteName;

    private LocalDateTime clockInTime;
}