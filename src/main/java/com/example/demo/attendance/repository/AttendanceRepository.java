package com.example.demo.attendance.repository;

import com.example.demo.attendance.entity.AttendanceLog;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface AttendanceRepository
        extends JpaRepository<AttendanceLog, Long> {

    Optional<AttendanceLog>
    findByWorkerIdAndClockOutTimeIsNull(Long workerId);

    Page<AttendanceLog>
    findByWorkerIdAndClockInTimeBetween(
            Long workerId,
            LocalDateTime from,
            LocalDateTime to,
            Pageable pageable
    );
}