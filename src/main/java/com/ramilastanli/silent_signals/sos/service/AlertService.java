package com.ramilastanli.silent_signals.sos.service;

import com.ramilastanli.silent_signals.sos.model.dto.SOSAlert;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final SimpMessagingTemplate messagingTemplate;

    public void sendPersonalAlert(Long targetUserId, String queue, Object payload) {
        messagingTemplate.convertAndSendToUser(
                targetUserId.toString(),
                queue,
                payload
        );
    }

    public void broadcastSOS(SOSAlert alert, Long contactUserId) {
        sendPersonalAlert(contactUserId, "/queue/sos", alert);
    }

    public void sendToUser(Long userId, String message) {
        sendPersonalAlert(userId, "/queue/sos-status", message);
    }
}