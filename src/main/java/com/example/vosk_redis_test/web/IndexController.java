package com.example.vosk_redis_test.web;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.example.vosk_redis_test.redis.RedisDataService;


@Controller
public class IndexController {

    private final RedisDataService redisDataService;

    public IndexController(RedisDataService redisDataService) {
        this.redisDataService = redisDataService;
    }

    @GetMapping("/")
    public String home(Model model) {
        return "index"; // src/main/resources/templates/index.html을 찾아 렌더링
    }

    @GetMapping
    @RequestMapping("/api/data")
    public ResponseEntity<Map<String, Object>> getNewData(
            @RequestParam(name = "lastTimestamp", required = false, defaultValue = "0") long lastTimestamp,
            @RequestParam(name = "uuid", required = false, defaultValue = "") String uuid) {

        List<String> newData = redisDataService.getNewData(uuid, lastTimestamp);

        // 최신 타임스탬프를 함께 반환하여 다음 요청에 사용하도록 합니다.
        long newTimestamp = System.currentTimeMillis();

        Map<String, Object> response = new HashMap<>();
        response.put("data", newData);
        response.put("lastTimestamp", newTimestamp);

        return ResponseEntity.ok(response);
    }
}