package com.ramilastanli.silent_signals.sos.service;

import com.ramilastanli.silent_signals.sos.model.dto.SOSAlert;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AlertService {

    private final SimpMessagingTemplate simpMessagingTemplate;

    public void broadcastSOS(SOSAlert alert, Long contactUserId) {
        String destination = "/queue/sos/" + contactUserId;
        simpMessagingTemplate.convertAndSend(destination,alert);
    }

    public void sendToUser(Long userId, String message) {
        String destination = "/queue/sos-status/" + userId;
        simpMessagingTemplate.convertAndSend(destination, message);
    }
}
