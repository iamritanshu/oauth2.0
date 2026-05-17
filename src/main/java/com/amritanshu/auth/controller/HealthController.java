package com.amritanshu.auth.controller;

import com.amritanshu.auth.dto.RedisHealthResponse;
import com.amritanshu.auth.service.RedisHealthService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/internal/health")
public class HealthController {

    private final RedisHealthService redisHealthService;

    public HealthController(RedisHealthService redisHealthService) {
        this.redisHealthService = redisHealthService;
    }

    @GetMapping("/redis")
    public ResponseEntity<RedisHealthResponse> redis() {
        RedisHealthResponse response = redisHealthService.check();
        return response.connected() ? ResponseEntity.ok(response) : ResponseEntity.internalServerError().body(response);
    }
}
