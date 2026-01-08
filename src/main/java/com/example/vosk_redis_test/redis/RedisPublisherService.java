package com.example.vosk_redis_test.redis;

import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.listener.ChannelTopic;
import org.springframework.stereotype.Service;


@Service
public class RedisPublisherService {

    private final RedisTemplate<String, String> redisTemplate;
    
    // RedisConfig에서 빈으로 등록한 ChannelTopic 주입
    private final ChannelTopic channelTopic; 

    public RedisPublisherService(RedisTemplate<String, String> redisTemplate, ChannelTopic channelTopic) {
        this.redisTemplate = redisTemplate;
        this.channelTopic = channelTopic;
    }

    /**
     * 지정된 채널에 메시지를 발행합니다.
     * * @param message 발행할 메시지
     */
    public void publish(String message) {
        System.out.println("Publishing message to Redis channel: " + channelTopic.getTopic());
        
        // RedisTemplate의 convertAndSend() 메서드를 사용하여 발행
        redisTemplate.convertAndSend(channelTopic.getTopic(), message);
    }
}
