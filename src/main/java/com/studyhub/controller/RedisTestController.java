package com.studyhub.controller;

import com.studyhub.common.Result;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/redis")
public class RedisTestController {

    private final StringRedisTemplate stringRedisTemplate;

    public RedisTestController(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }
    @GetMapping("/test")
    public Result<String> test(
            @AuthenticationPrincipal Integer userId) {

        // 这里由你完成 Redis 写入和读取
        stringRedisTemplate.opsForValue().set("test", "test");
        String test = stringRedisTemplate.opsForValue().get("test");
        return Result.success(test);
    }
    @GetMapping("/hash_test")
    public Result<Void> hashTest(
            @AuthenticationPrincipal Integer userId) {
        String key = "studyhub:user:" + userId;
        stringRedisTemplate.opsForHash().put(key, "username", "Jack");
        stringRedisTemplate.opsForHash().put(key,"role","student");
        stringRedisTemplate.opsForHash().put(key,"project","StudyHub");
        String test = (String) stringRedisTemplate.opsForHash().get(key,"username");
        return Result.success();
    }
    @GetMapping("/list")
    public Result<Void> listTest(
            @AuthenticationPrincipal Integer userId) {
        String key = "studyhub:learning_history:" + userId;
        stringRedisTemplate.opsForList().leftPush(key, "Jack");
        stringRedisTemplate.opsForList().leftPush(key, "student");
        stringRedisTemplate.opsForList().leftPush(key, "StudyHub");
        List<String> test = (List<String>) stringRedisTemplate.opsForList().range(key, 0L, -1);
        return Result.success();
    }
    @PostMapping("/set")
    public Result<Set<String>> setTest(
            @AuthenticationPrincipal Integer userId) {
        stringRedisTemplate.opsForSet().add("studyhub:subjects"+userId, "Java", "Spring Boot", "Redis", "Java");
        Set<String> test = stringRedisTemplate.opsForSet().members("studyhub:subjects"+userId);
        return Result.success(test);
    }
}