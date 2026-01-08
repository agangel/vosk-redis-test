package com.example.vosk_redis_test.redis;

import org.springframework.data.redis.connection.Message;
import org.springframework.data.redis.connection.MessageListener;
import org.springframework.stereotype.Component;

import com.example.vosk_redis_test.websocket.RedisWebSocketHandler;


@Component
public class RedisSubscriber implements MessageListener {

    private final RedisWebSocketHandler redisWebSocketHandler;

    public RedisSubscriber(RedisWebSocketHandler redisWebSocketHandler) {
        this.redisWebSocketHandler = redisWebSocketHandler;
    }

    @Override
    public void onMessage(Message message, byte[] pattern) {
        try {
            // Redis로부터 수신한 메시지 역직렬화
            String rawMessage = new String(message.getBody());

            // 웹소켓 핸들러를 통해 연결된 모든 클라이언트에게 메시지 전송
            redisWebSocketHandler.broadcastMessage(rawMessage);
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}