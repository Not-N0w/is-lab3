package com.github.not.n0w.islab3.controller;

import com.github.not.n0w.islab3.aspect.CacheStatisticsAspect;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cache")
@RequiredArgsConstructor
public class CacheController {

    private final CacheStatisticsAspect cacheStatisticsAspect;

    @PutMapping("/logging")
    public void setLogging(@RequestParam("enabled") boolean enabled) {
        cacheStatisticsAspect.setEnabled(enabled);
    }
}