package com.example.vosk_redis_test.websocket;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;

@Component
public class RedisWebSocketHandler extends AbstractWebSocketHandler {


    // 연결된 세션들을 저장하는 리스트 (동기화 처리)
    private final List<WebSocketSession> sessions = Collections.synchronizedList(new ArrayList<>());

    // 메시지 수신 시 호출되는 메소드
    @Override
    public void handleTextMessage(WebSocketSession session, TextMessage message) {
        // 클라이언트로부터 메시지를 받을 때의 로직 (필요 시 구현)
    }

    // 연결 수립 후 호출되는 메소드
    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        System.out.println("New WebSocket session established: " + session.getId());
    }

    // 연결 종료 후 호출되는 메소드
    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        System.out.println("WebSocket session closed: " + session.getId());
    }

    // 모든 연결된 클라이언트에게 메시지를 전송하는 메소드
    public void broadcastMessage(String message) {
        // 메시지 생성
        TextMessage textMessage = new TextMessage(message);

        // 모든 세션에 메시지 전송
        sessions.forEach(session -> {
            try {
                if (session.isOpen()) {
                    session.sendMessage(textMessage);
                }
            } catch (IOException e) {
                // 메시지 전송 중 오류 처리
                e.printStackTrace();
            }
        });
    }
}
