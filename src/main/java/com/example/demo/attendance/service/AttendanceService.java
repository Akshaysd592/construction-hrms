package com.example.demo.attendance.service;

import com.example.demo.attendance.dto.ActiveWorkerCache;
import com.example.demo.attendance.dto.AttendanceLogResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

public interface AttendanceService {
    void clockIn(Long workerId, Long siteId);
    void clockOut(Long workerId);
    Page<AttendanceLogResponse> getAttendanceHistory(
            Long workerId,
            LocalDate from,
            LocalDate to,
            Pageable pageable
    );
    List<ActiveWorkerCache> getActiveWorkers();
}
