package com.ramilastanli.silent_signals.sos;

import com.ramilastanli.silent_signals.sos.model.dto.LocationUpdate;
import com.ramilastanli.silent_signals.sos.service.SosService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class SosLocationController {

    private final SosService sosService;
    private final SimpMessagingTemplate template;

    @MessageMapping("/sos/location-update")
    public void handleLocationUpdate(@Payload LocationUpdate update) {
        sosService.updateLiveLocation(update.getVictimId(),update.getLatitude(),update.getLongitude());

        template.convertAndSend("/topic/sos/tracker/" + update.getVictimId(),update);
    }
}
