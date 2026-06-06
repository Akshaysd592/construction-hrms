package com.example.demo.attendance.service;

import com.example.demo.attendance.entity.AttendanceLog;
import com.example.demo.attendance.repository.AttendanceRepository;
import com.example.demo.common.exception.ConflictException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.site.entity.Site;
import com.example.demo.site.repository.SiteRepository;
import com.example.demo.worker.entity.Worker;
import com.example.demo.worker.repository.WorkerRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class AttendanceLogServiceImpl implements AttendanceService {

    @Autowired
   private WorkerRepository workerRepository;

    @Autowired
    private SiteRepository siteRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Override
    @Transactional
    public void clockIn(Long workerId, Long siteId) {

        Worker worker = workerRepository
                .findByIdAndActiveTrue(workerId)
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Worker not found or inactive: " + workerId
                                )
                );

        Site site = siteRepository
                .findByIdAndActiveTrue(siteId)
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException(
                                        "Site not found or inactive: " + workerId
                                )
                );

        attendanceRepository
                .findByWorkerIdAndClockOutTimeIsNull(workerId)
                .ifPresent(a -> {
                    throw new ConflictException(
                            "Worker already clocked in"
                    );
                });

        AttendanceLog attendance = AttendanceLog.builder()
                .worker(worker)
                .site(site)
                .clockInTime(LocalDateTime.now())
                .flagged(false)
                .build();

        attendanceRepository.save(attendance);
    }

    @Override
    public void clockOut(Long workerId) {

    }
}
