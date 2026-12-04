package com.realtime.eventplatform.websocket;

import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.socket.CloseStatus;
import org.springframework.web.socket.TextMessage;
import org.springframework.web.socket.WebSocketSession;
import org.springframework.web.socket.handler.TextWebSocketHandler;

/**
 * Pushes processed-event notifications to connected clients.
 * Authentication is intentionally left to the handshake interceptor in a
 * later step — see {@code docs/adr/}.
 */
@Component
public class EventWebSocketHandler extends TextWebSocketHandler {

    private static final Logger log = LoggerFactory.getLogger(EventWebSocketHandler.class);

    private final Set<WebSocketSession> sessions = ConcurrentHashMap.newKeySet();

    @Override
    public void afterConnectionEstablished(WebSocketSession session) {
        sessions.add(session);
        log.info("ws connected: {}", session.getId());
    }

    @Override
    public void afterConnectionClosed(WebSocketSession session, CloseStatus status) {
        sessions.remove(session);
        log.info("ws disconnected: {}", session.getId());
    }

    public void broadcast(String message) {
        TextMessage payload = new TextMessage(message);
        sessions.removeIf(session -> {
            try {
                if (session.isOpen()) {
                    session.sendMessage(payload);
                    return false;
                }
                return true;
            } catch (Exception e) {
                log.warn("ws send failed for {}: {}", session.getId(), e.getMessage());
                return true;
            }
        });
    }
}
