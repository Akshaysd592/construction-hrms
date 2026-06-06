# Construction Workforce HRMS - Attendance & Overtime Management

## Overview

This project extends the existing Spring Boot HRMS system with a workforce attendance and overtime settlement engine designed for construction companies.

The solution enables:

- Worker clock-in and clock-out management
- Site-based attendance tracking
- Automatic overtime calculation
- Monthly overtime summaries
- Overtime settlement processing
- Structured exception handling
- PostgreSQL (Supabase) integration
- Redis-based active worker tracking (In Progress)

---

# Tech Stack

| Technology | Usage |
|------------|--------|
| Java 17 | Backend Runtime |
| Spring Boot | REST APIs |
| Spring Data JPA | ORM |
| Hibernate | Persistence |
| PostgreSQL (Supabase) | Database |
| Maven | Build Tool |
| Lombok | Boilerplate Reduction |
| Redis | Active Worker Cache |
| Git/GitHub | Version Control |

---

# Project Structure

src/main/java/com/example/demo

├── attendance
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
│
├── overtime
│   ├── controller
│   ├── dto
│   ├── entity
│   ├── repository
│   └── service
│
├── worker
│   ├── entity
│   └── repository
│
├── site
│   ├── entity
│   └── repository
│
├── common
│   ├── enums
│   ├── exception
│   └── response

---

# Database Design

## Worker

Stores worker information.

Fields:

- id
- name
- phone
- designation
- dailyWageRate
- active

Designation Enum:

- MASON
- ELECTRICIAN
- PLUMBER
- SUPERVISOR
- HELPER

---

## Site

Stores construction site details.

Fields:

- id
- siteName
- location
- active

---

## AttendanceLog

Stores worker attendance records.

Fields:

- id
- worker
- site
- clockInTime
- clockOutTime
- totalHoursWorked
- overtimeHours
- flagged

Business Notes:

- One active attendance per worker.
- Attendance exceeding 16 hours is flagged.

---

## OvertimeEntry

Stores overtime settlement data.

Fields:

- id
- worker
- attendanceLog
- overtimeDate
- overtimeHours
- overtimeRateApplied
- amount
- settlementStatus

Settlement Status:

- PENDING
- SETTLED

---

# Business Rules

## Clock-In Rules

- Worker must exist.
- Worker must be active.
- Site must exist.
- Site must be active.
- Worker cannot clock in twice.

---

## Clock-Out Rules

- Worker must have an active attendance.
- Total hours are calculated automatically.
- Attendance exceeding 16 hours is flagged.

---

## Overtime Rules

Standard Shift:

8 Hours

Overtime:

Any hours beyond 8.

Overtime Rates:

First 2 Hours:
1.5x

Remaining Hours:
2x

Example:

Daily Wage = ₹800

Hourly Wage = ₹100

Overtime = 4 Hours

Calculation:

2 × 100 × 1.5 = 300

2 × 100 × 2 = 400

Total Overtime = ₹700

---

## Monthly Cap

Maximum overtime allowed per worker:

60 Hours

If a worker exceeds 60 hours:

- Attendance is still recorded.
- Overtime entry is capped at remaining hours.

---

## Settlement Rules

- Current month cannot be settled.
- Only completed months can be settled.
- Settled entries cannot be modified.
- Settlement returns total payout amount.

---

# APIs

## Attendance

### Clock In

POST

/api/attendance/clock-in

Request:

{
"workerId": 1,
"siteId": 1
}

---

### Clock Out

POST

/api/attendance/clock-out

Request:

{
"workerId": 1
}

---

### Attendance History

GET

/api/attendance/log

Query Params:

workerId
from
to
page
size

Example:

/api/attendance/log?workerId=1&from=2026-06-01&to=2026-06-30&page=0&size=20

---

## Overtime

### Monthly Summary

GET

/api/overtime/summary/{workerId}?month=2026-06

Example:

/api/overtime/summary/1?month=2026-06

---

### Settle Overtime

POST

/api/overtime/settle/{workerId}?month=2026-05

Example:

/api/overtime/settle/1?month=2026-05

---

# Pagination

Attendance history uses Spring Pageable.

Default:

Page = 0
Size = 20

Benefits:

- Prevents loading entire attendance table.
- Improves performance.
- Eliminates LF-203 issue.

---

# Query Optimization

Attendance history uses:

@EntityGraph

to eagerly fetch:

- Worker
- Site

Benefits:

- Prevents N+1 Query Problem.
- Reduces database round-trips.
- Improves response time.

---

# Error Handling

Global Exception Handling implemented.

Example Response:

{
"error": "DUPLICATE_CLOCK_IN",
"message": "Worker is already clocked in",
"timestamp": "2026-06-06T10:30:00Z"
}

HTTP Codes:

400 - Validation Errors

404 - Resource Not Found

409 - Conflict

500 - Internal Server Error

---

# Local Setup

## Prerequisites

- Java 17
- Maven
- PostgreSQL / Supabase
- Git

---

## Environment Variables

Do NOT commit credentials.

Example:

DB_URL=jdbc:postgresql://xxxx.supabase.co:5432/postgres

DB_USERNAME=postgres

DB_PASSWORD=********

---

## application.properties

spring.profiles.active=local

---

## Run Application

mvn clean install

mvn spring-boot:run

---

# Current Status

Implemented:

✔ Worker Management Schema

✔ Site Management Schema

✔ Attendance Management

✔ Overtime Calculation

✔ Overtime Summary

✔ Overtime Settlement

✔ Pagination

✔ Query Optimization

✔ Structured Error Handling

In Progress:

🔄 Redis Active Worker Cache

🔄 CORS Configuration

🔄 Redis Graceful Degradation

🔄 Transactional Settlement Events

🔄 Connection Pool Optimization

---

# Assumptions

- Standard shift = 8 hours.
- Daily wage divided by 8 gives hourly rate.
- Overtime is calculated per attendance record.
- Monthly overtime cap applies per worker.
- One worker can have only one active attendance at a time.

---

# Author

Akshay Dhobale

Java Full Stack Developer