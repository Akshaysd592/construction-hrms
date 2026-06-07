package com.example.demo.attendance.cache;


import com.example.demo.attendance.dto.ActiveWorkerCache;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.data.redis.core.RedisTemplate;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Repository
@RequiredArgsConstructor
public class ActiveWorkerCacheRepository {

    private static final String ACTIVE_WORKERS_KEY = "active_workers";

    private final RedisTemplate<String, Object> redisTemplate;

    public void save(ActiveWorkerCache worker) {

        System.out.println("=== ENTERED CACHE REPOSITORY ===");

        redisTemplate.opsForHash().put(
                ACTIVE_WORKERS_KEY,
                worker.getWorkerId().toString(),
                worker
        );

        System.out.println("=== HASH PUT DONE ===");

        Long size = redisTemplate.opsForHash().size(ACTIVE_WORKERS_KEY);

        System.out.println("HASH SIZE = " + size);

        redisTemplate.expire(
                ACTIVE_WORKERS_KEY,
                Duration.ofHours(16)
        );

        System.out.println("=== CACHE SAVE FINISHED ===");
    }

    public List<ActiveWorkerCache> findAll() {

        List<Object> values =
                redisTemplate.opsForHash()
                        .values(ACTIVE_WORKERS_KEY);

        List<ActiveWorkerCache> workers =
                new ArrayList<>();

        for (Object value : values) {
            workers.add((ActiveWorkerCache) value);
        }

        return workers;
    }

    public void remove(Long workerId) {

        redisTemplate.opsForHash().delete(
                ACTIVE_WORKERS_KEY,
                workerId.toString()
        );
    }

}