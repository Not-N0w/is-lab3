package com.github.not.n0w.islab3.aspect;

import jakarta.persistence.EntityManagerFactory;
import lombok.RequiredArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.annotation.AfterReturning;
import org.aspectj.lang.annotation.Aspect;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.stereotype.Component;

@Aspect
@Component
@Slf4j
@RequiredArgsConstructor
public class CacheStatisticsAspect {

    private final EntityManagerFactory entityManagerFactory;

    @Setter
    private volatile boolean enabled = false;

    @AfterReturning("within(com.github.not.n0w.islab3.controller.*)")
    public void logStatistics() {
        if (!enabled) return;

        Statistics statistics = entityManagerFactory
                .unwrap(SessionFactory.class)
                .getStatistics();

        log.info("L2 Cache: hits={}, misses={}, puts={}",
                statistics.getSecondLevelCacheHitCount(),
                statistics.getSecondLevelCacheMissCount(),
                statistics.getSecondLevelCachePutCount());
    }
}