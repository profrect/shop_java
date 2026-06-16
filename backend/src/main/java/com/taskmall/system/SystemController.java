package com.taskmall.system;

import com.taskmall.common.ApiResponse;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@RestController
@RequestMapping("/system")
public class SystemController {

    private final StringRedisTemplate redisTemplate;

    public SystemController(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping("/health")
    public ApiResponse<Map<String, Object>> health() {
        var redisStatus = "UP";
        try {
            redisTemplate.opsForValue().set("task-mall:health:last-check", Instant.now().toString());
        } catch (Exception exception) {
            redisStatus = "DOWN";
        }

        return ApiResponse.ok(Map.of(
                "service", "task-mall-backend",
                "status", "UP",
                "redis", redisStatus,
                "time", Instant.now().toString()
        ));
    }
}