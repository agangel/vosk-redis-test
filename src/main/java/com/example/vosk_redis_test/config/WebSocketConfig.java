package com.example.vosk_redis_test.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.socket.config.annotation.EnableWebSocket;
import org.springframework.web.socket.config.annotation.WebSocketConfigurer;
import org.springframework.web.socket.config.annotation.WebSocketHandlerRegistry;

import com.example.vosk_redis_test.websocket.RedisWebSocketHandler;
import com.example.vosk_redis_test.websocket.VoskWebSocketHandler;



@Configuration
@EnableWebSocket
public class WebSocketConfig implements WebSocketConfigurer {

    private final VoskWebSocketHandler voskWebSocketHandler;
    private final RedisWebSocketHandler redisWebSocketHandler;

    public WebSocketConfig(VoskWebSocketHandler voskWebSocketHandler,RedisWebSocketHandler redisWebSocketHandler ) {
        this.voskWebSocketHandler = voskWebSocketHandler;
        this.redisWebSocketHandler = redisWebSocketHandler;
    }

    @Override
    public void registerWebSocketHandlers(WebSocketHandlerRegistry registry) {
        registry.addHandler(voskWebSocketHandler, "/speech-to-text")
                .setAllowedOrigins("*");

        registry.addHandler(redisWebSocketHandler, "/redis-to-text")
                .setAllowedOrigins("*");
    }
}