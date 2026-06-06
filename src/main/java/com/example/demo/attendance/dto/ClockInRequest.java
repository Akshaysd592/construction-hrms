package com.example.demo.attendance.dto;

import lombok.Data;

@Data
public class ClockInRequest {
    private Long workerId;
    private long siteId;
}
