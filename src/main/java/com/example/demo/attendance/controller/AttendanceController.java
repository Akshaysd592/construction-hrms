package com.example.demo.attendance.controller;

import com.example.demo.attendance.dto.ActiveWorkerCache;
import com.example.demo.attendance.dto.AttendanceLogResponse;
import com.example.demo.attendance.dto.ClockInRequest;
import com.example.demo.attendance.dto.ClockOutRequest;
import com.example.demo.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/attendance")
@RequiredArgsConstructor
public class AttendanceController {


    private final AttendanceService attendanceService;

    @PostMapping("/clock-in")
    public ResponseEntity<String> clockIn(
            @RequestBody ClockInRequest request
    ) {

        attendanceService.clockIn(
                request.getWorkerId(),
                request.getSiteId()
        );

        return ResponseEntity.ok(
                "Worker clocked in successfully"
        );
    }

    @PostMapping("/clock-out")
    public ResponseEntity<String> clockOut(
            @RequestBody ClockOutRequest request
    ) {

        attendanceService.clockOut(
                request.getWorkerId()
        );

        return ResponseEntity.ok(
                "Worker clocked out successfully"
        );
    }

    @GetMapping("/log")
    public ResponseEntity<Page<AttendanceLogResponse>>
    getAttendanceHistory(

            @RequestParam Long workerId,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate from,

            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate to,

            @RequestParam(defaultValue = "0")
            int page,

            @RequestParam(defaultValue = "20")
            int size
    ) {

        Pageable pageable =
                PageRequest.of(page, size);

        return ResponseEntity.ok(
                attendanceService.getAttendanceHistory(
                        workerId,
                        from,
                        to,
                        pageable
                )
        );
    }

    @GetMapping("/active")
    public ResponseEntity<List<ActiveWorkerCache>> getActiveWorkers() {

        return ResponseEntity.ok(
                attendanceService.getActiveWorkers()
        );
    }

}
