package com.example.vosk_redis_test.redis;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
public class RedisDataService {

    private final RedisTemplate<String, String> redisTemplate;
    private static final String ZSET_KEY = "vosk:sorted-set:";

    public RedisDataService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    /**
     * 새로운 데이터를 Redis Sorted Set에 추가합니다. (발행 로직 대체)
     */
    public void addData(String uuid,String data) {
        long timestamp = System.currentTimeMillis();
        redisTemplate.opsForZSet().add(ZSET_KEY+uuid, data, timestamp);
        System.out.println("Added new data with timestamp: " + timestamp);
    }

    /**
     * 특정 타임스탬프 이후에 추가된 데이터를 조회합니다.
     * @param lastFetchTimestamp 마지막으로 데이터를 가져온 타임스탬프 (밀리초)
     * @return 새로운 데이터 목록
     */
    public List<String> getNewData(String uuid,long lastFetchTimestamp) {
        long now = System.currentTimeMillis();
        
        // ZRANGEBYSCORE 명령어를 사용하여 특정 점수 범위의 데이터를 조회합니다.
        // from: lastFetchTimestamp (포함하지 않음)
        // to: now (포함)
        Set<String> newDataSet = redisTemplate.opsForZSet()
                .rangeByScore(ZSET_KEY+uuid, lastFetchTimestamp, now);

        if (newDataSet == null || newDataSet.isEmpty()) {
            return Collections.emptyList();
        }

        return new ArrayList<>(newDataSet);
    }
    /**
     * 특정 키를 Redis에서 삭제합니다.
     * @param key 삭제할 키
     * @return 삭제 성공 여부 (true/false)
     */
    public Boolean deleteKey(String uuid) {
        return redisTemplate.delete(ZSET_KEY+uuid);
    }
}