package com.ramilastanli.silent_signals.sos.controller;

import com.ramilastanli.silent_signals.sos.model.dto.LocationUpdate;
import com.ramilastanli.silent_signals.sos.service.SosService;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
@RequiredArgsConstructor
public class SosLocationController {

    private final SosService sosService;

    @MessageMapping("/sos/location-update")
    public void handleLocationUpdate(@Payload LocationUpdate update) {
        sosService.updateLiveLocation(update.getVictimId(), update.getLatitude(), update.getLongitude());

        sosService.resetInactivityTimer(update.getVictimId());

        sosService.updateLastKnownLocation(update.getVictimId(), update.getLatitude(), update.getLongitude());
    }
}
