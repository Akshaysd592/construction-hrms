package com.example.demo.worker.repository;

import com.example.demo.worker.entity.Worker;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WorkerRepository extends JpaRepository<Worker, Long> {
    Optional<Worker> findByPhone(String phone);
    Optional<Worker> findByIdAndActiveTrue(Long id);
}