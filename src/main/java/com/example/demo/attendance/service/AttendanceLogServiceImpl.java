package com.example.demo.attendance.service;

import com.example.demo.attendance.cache.ActiveWorkerCacheRepository;
import com.example.demo.attendance.dto.ActiveWorkerCache;
import com.example.demo.attendance.dto.AttendanceLogResponse;
import com.example.demo.attendance.entity.AttendanceLog;
import com.example.demo.attendance.repository.AttendanceRepository;
import com.example.demo.common.enums.SettlementStatus;
import com.example.demo.common.exception.ConflictException;
import com.example.demo.common.exception.ResourceNotFoundException;
import com.example.demo.overtime.entity.OvertimeEntry;
import com.example.demo.overtime.repository.OvertimeRepository;
import com.example.demo.site.entity.Site;
import com.example.demo.site.repository.SiteRepository;
import com.example.demo.worker.entity.Worker;
import com.example.demo.worker.repository.WorkerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.*;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AttendanceLogServiceImpl implements AttendanceService {

    @Autowired
   private WorkerRepository workerRepository;

    @Autowired
    private SiteRepository siteRepository;

    @Autowired
    private AttendanceRepository attendanceRepository;

    @Autowired
    private OvertimeRepository overtimeRepository;

    @Autowired
    private final ActiveWorkerCacheRepository activeWorkerCacheRepository;

    @Override
    @Transactional
    public void clockIn(Long workerId, Long siteId) {

        Worker worker = workerRepository
                .findByIdAndActiveTrue(workerId)
                .orElseThrow(
                        () ->
                                new ResourceNotFoundException("Worker not found or inactive: " + workerId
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

        AttendanceLog savedAttendance = attendanceRepository.save(attendance);
        System.out.println("=== REDIS SAVE CALLED ===");
        activeWorkerCacheRepository.save(
                ActiveWorkerCache.builder()
                        .workerId(worker.getId())
                        .workerName(worker.getName())
                        .siteId(site.getId())
                        .siteName(site.getSiteName())
                        .clockInTime(savedAttendance.getClockInTime())
                        .build()
        );

    }

    @Override
    @Transactional
    public void clockOut(Long workerId) {

        AttendanceLog attendance =
                attendanceRepository
                        .findByWorkerIdAndClockOutTimeIsNull(workerId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                        "No active attendance found"));

        LocalDateTime clockOutTime = LocalDateTime.now();

        BigDecimal totalHours =
                calculateTotalHours(
                        attendance.getClockInTime(),
                        clockOutTime
                );

        BigDecimal overtimeHours =
                calculateOvertimeHours(totalHours);

        BigDecimal cappedOvertime =
                applyMonthlyCap(workerId, overtimeHours);

        attendance.setClockOutTime(clockOutTime);
        attendance.setTotalHoursWorked(totalHours);
        attendance.setOvertimeHours(cappedOvertime);

        if (totalHours.compareTo(BigDecimal.valueOf(16)) > 0) {
            attendance.setFlagged(true);
        }

        attendanceRepository.save(attendance);
        activeWorkerCacheRepository.remove(workerId);

        if (cappedOvertime.compareTo(BigDecimal.ZERO) > 0) {

            BigDecimal amount =
                    calculateOvertimeAmount(
                            cappedOvertime,
                            attendance.getWorker().getDailyWageRate()
                    );

            OvertimeEntry overtimeEntry =
                    OvertimeEntry.builder()
                            .worker(attendance.getWorker())
                            .attendanceLog(attendance)
                            .overtimeDate(LocalDate.now())
                            .overtimeHours(cappedOvertime)
                            .overtimeRateApplied(
                                    getHourlyRate(
                                            attendance.getWorker()
                                                    .getDailyWageRate()
                                    )
                            )
                            .amount(amount)
                            .settlementStatus(
                                    SettlementStatus.PENDING
                            )
                            .build();

            overtimeRepository.save(overtimeEntry);
        }
    }

    @Override
    public Page<AttendanceLogResponse> getAttendanceHistory(Long workerId, LocalDate from, LocalDate to, Pageable pageable) {
        Page<AttendanceLog> logs =
                attendanceRepository
                        .findByWorkerIdAndClockInTimeBetween(
                                workerId,
                                from.atStartOfDay(),
                                to.atTime(LocalTime.MAX),
                                pageable
                        );

        return logs.map(this::mapToResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ActiveWorkerCache> getActiveWorkers() {

        return activeWorkerCacheRepository.findAll();
    }

    private AttendanceLogResponse mapToResponse(
            AttendanceLog attendanceLog
    ) {
        return AttendanceLogResponse.builder()
                .attendanceId(attendanceLog.getId())
                .workerId(attendanceLog.getWorker().getId())
                .workerName(attendanceLog.getWorker().getName())
                .siteName(attendanceLog.getSite().getSiteName())
                .clockInTime(attendanceLog.getClockInTime())
                .clockOutTime(attendanceLog.getClockOutTime())
                .totalHoursWorked(attendanceLog.getTotalHoursWorked())
                .overtimeHours(attendanceLog.getOvertimeHours())
                .flagged(attendanceLog.getFlagged())
                .build();
    }

    private BigDecimal calculateTotalHours(
            LocalDateTime clockIn,
            LocalDateTime clockOut
    ) {

        Duration duration =
                Duration.between(clockIn, clockOut);

        return BigDecimal.valueOf(duration.toMinutes())
                .divide(
                        BigDecimal.valueOf(60),
                        2,
                        RoundingMode.HALF_UP
                );
    }

    private BigDecimal calculateOvertimeHours(
            BigDecimal totalHours
    ) {

        BigDecimal overtime =
                totalHours.subtract(BigDecimal.valueOf(8));

        return overtime.compareTo(BigDecimal.ZERO) > 0
                ? overtime
                : BigDecimal.ZERO;
    }

    private BigDecimal applyMonthlyCap(
            Long workerId,
            BigDecimal overtimeHours
    ) {

        YearMonth currentMonth =
                YearMonth.now();

        BigDecimal currentMonthHours =
                overtimeRepository.getMonthlyOvertimeHours(
                        workerId,
                        currentMonth.atDay(1),
                        currentMonth.atEndOfMonth()
                );

        BigDecimal remaining =
                BigDecimal.valueOf(60)
                        .subtract(currentMonthHours);

        if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }

        return overtimeHours.min(remaining);
    }

    private BigDecimal getHourlyRate(
            BigDecimal dailyWage
    ) {

        return dailyWage.divide(
                BigDecimal.valueOf(8),
                2,
                RoundingMode.HALF_UP
        );
    }

    private BigDecimal calculateOvertimeAmount(
            BigDecimal overtimeHours,
            BigDecimal dailyWage
    ) {

        BigDecimal hourlyRate =
                getHourlyRate(dailyWage);

        BigDecimal firstTwoHours =
                overtimeHours.min(
                        BigDecimal.valueOf(2)
                );

        BigDecimal firstAmount =
                firstTwoHours
                        .multiply(hourlyRate)
                        .multiply(BigDecimal.valueOf(1.5));

        BigDecimal remainingHours =
                overtimeHours.subtract(firstTwoHours);

        if (remainingHours.compareTo(BigDecimal.ZERO) < 0) {
            remainingHours = BigDecimal.ZERO;
        }

        BigDecimal secondAmount =
                remainingHours
                        .multiply(hourlyRate)
                        .multiply(BigDecimal.valueOf(2));

        return firstAmount.add(secondAmount);
    }
}
