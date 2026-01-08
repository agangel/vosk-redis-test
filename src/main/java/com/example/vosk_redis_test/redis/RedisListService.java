package com.example.vosk_redis_test.redis;

import org.springframework.data.redis.core.ListOperations;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class RedisListService {

    private static final String REDIS_LIST_KEY = "vosk:list:";
    private final ListOperations<String, String> listOperations;
    private final RedisTemplate<String, String> redisTemplate;

    public RedisListService(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
        this.listOperations = redisTemplate.opsForList();
    }

    /**
     * 사용자가 입력한 텍스트를 리스트에 추가 (RPUSH)
     * @param text 웹 화면에서 받은 텍스트
     */
    public void addToList(String uuid ,String text) {
        listOperations.rightPush(REDIS_LIST_KEY+uuid, text);
    }

    /**
     * Redis 리스트에 저장된 모든 데이터를 조회
     * @return 리스트 데이터
     */
    public List<String> getAllListItems() {
        return listOperations.range(REDIS_LIST_KEY, 0, -1);
    }

     /**
     * 특정 키를 Redis에서 삭제합니다.
     * @param key 삭제할 키
     * @return 삭제 성공 여부 (true/false)
     */
    public Boolean deleteKey(String uuid) {
        return redisTemplate.delete(REDIS_LIST_KEY+uuid);
    }
}