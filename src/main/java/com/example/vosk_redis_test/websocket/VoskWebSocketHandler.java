package com.example.vosk_redis_test.websocket;

import java.io.IOException;
import java.nio.ByteBuffer;

import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.BinaryMessage;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.AbstractWebSocketHandler;
import org.vosk.LibVosk;
import org.vosk.LogLevel;
import org.vosk.Model;
import org.vosk.Recognizer;

import com.example.vosk_redis_test.redis.RedisDataService;
import com.example.vosk_redis_test.redis.RedisListService;
import com.example.vosk_redis_test.redis.RedisPublisherService;


@Component
public class VoskWebSocketHandler extends AbstractWebSocketHandler {

    private final RedisListService redisListService;// 리스트 형식으로 데이터 넣기

    private final RedisDataService redisDataService;// 정렬 Set 형식으로 데이터 넣기 키값은 타임스탬프

    private final RedisPublisherService publisherService;

    private Recognizer recognizer;

    private Model model;

    public VoskWebSocketHandler(RedisListService redisListService, RedisDataService redisDataService,
            RedisPublisherService publisherService) {
        this.redisListService = redisListService;
        this.redisDataService = redisDataService;
        this.publisherService = publisherService;
        LibVosk.setLogLevel(LogLevel.INFO);
        try {
            Resource resource = new ClassPathResource("vosk-model/vosk-model-small-ko-0.22");
            // Vosk 모델 경로 지정
            this.model = new Model(resource.getFile().getAbsolutePath());
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @Override
    public void afterConnectionEstablished(WebSocketSession session) throws Exception {
        System.out.println("WebSocket Connection Established: " + session.getId());
        if (model != null) {
            // this.recognizer = new Recognizer(model, 24100); // 클라이언트에서 전송할 오디오 샘플링 레이트와
            // 일치해야 합니다.
            // this.recognizer = new Recognizer(model, 44100); // 클라이언트에서 전송할 오디오 샘플링 레이트와
            // 일치해야 합니다.
            this.recognizer = new Recognizer(model, 16000); // 클라이언트에서 전송할 오디오 샘플링 레이트와 일치해야 합니다.
            this.recognizer.setWords(true);// 단어 인식 활성화
            this.recognizer.setPartialWords(true);// 부분 단어 인식 활성화
            // this.recognizer.setMaxAlternatives(3);// 최대 대안 개수 설정 (기본값은 0, 즉 대안 없음)
            // this.recognizer.setGrammar("[\"안녕\", \"음악 재생\", \"뉴스 틀어줘\"]");// 특정 문장만 인식하도록
            // 문법 설정 (예시)
        }
    }

    @Override
    protected void handleBinaryMessage(WebSocketSession session, BinaryMessage message) throws Exception {
        if (recognizer == null) {
            return;
        }
        String uuid = session.getUri().getQuery().replaceAll("^uuid=|&.*$", "");

        ByteBuffer buffer = message.getPayload();
        byte[] audioBytes = new byte[buffer.remaining()];
        buffer.get(audioBytes);

        // Vosk Recognizer에 음성 데이터 전달
        boolean isFinal = recognizer.acceptWaveForm(audioBytes, audioBytes.length);

        if (isFinal) {
            String lastResult = (String) session.getAttributes().get("lastResult");
            // 최종 인식 결과
            String result = recognizer.getResult();
            // 새로운 문장 인식을 위해 recognizer 초기화
            recognizer.reset();
            if (!result.equals(lastResult)) {
                session.getAttributes().put("lastResult", result);
                // 비어있는 결과는 무시
                System.out.println("Result: " + result);
                session.sendMessage(new TextMessage(result));// 클라이언트에 최종 결과 전송
                redisDataService.addData(uuid, result);// Redis Sorted Set에 추가
                // redisListService.addToList(uuid,result);// Redis 리스트에 추가
                publisherService.publish(result);// Redis 채널에 발행

            }
        } else {
            String lastPartialResult = (String) session.getAttributes().get("lastPartialResult");
            // 부분 인식 결과 (실시간 스트리밍)
            String partialResult = recognizer.getPartialResult();
            if (!partialResult.equals(lastPartialResult)) {
                session.getAttributes().put("lastPartialResult", partialResult);
                // 비어있는 결과는 무시
                System.out.println("Partial Result: " + partialResult);
                session.sendMessage(new TextMessage(partialResult));// 클라이언트에 부분 결과 전송
                redisDataService.addData(uuid, partialResult);// Redis Sorted Set에 추가
                // redisListService.addToList(uuid,partialResult);// Redis 리스트에 추가
                publisherService.publish(partialResult);// Redis 채널에 발행
            }
        }
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) throws Exception {
        System.out.println("WebSocket Connection Closed: " + session.getId());
        String uuid = session.getUri().getQuery().replaceAll("^uuid=|&.*$", "");
        // redisListService.deleteKey(uuid);//리스트 형식 데이터 삭제
        redisDataService.deleteKey(uuid);// 리스트 형식 데이터 삭제
        if (recognizer != null) {
            recognizer.close();
        }
    }

    @Override
    public void handleTransportError(WebSocketSession session, Throwable exception) throws Exception {
        System.out.println("WebSocket Transport Error: " + exception.getMessage());
    }
}
