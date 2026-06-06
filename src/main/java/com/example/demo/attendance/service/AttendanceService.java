package com.example.demo.attendance.service;

public interface AttendanceService {
    void clockIn(Long workerId, Long siteId);
    void clockOut(Long workerId);
}
