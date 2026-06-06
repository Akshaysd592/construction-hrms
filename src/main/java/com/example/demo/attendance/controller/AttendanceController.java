package com.example.demo.attendance.controller;

import com.example.demo.attendance.dto.ClockInRequest;
import com.example.demo.attendance.dto.ClockOutRequest;
import com.example.demo.attendance.service.AttendanceService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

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

}
