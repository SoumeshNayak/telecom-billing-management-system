
package com.telecom.plan.controller;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class RedisTestController {

    private final StringRedisTemplate redisTemplate;

    public RedisTestController(StringRedisTemplate redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @GetMapping("/api/redis-test")
    public String testRedis() {

        redisTemplate.opsForValue()
                .set("telecom:test", "Redis Connected Successfully");

        return redisTemplate.opsForValue()
                .get("telecom:test");
    }
}
