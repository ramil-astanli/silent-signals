package com.ramilastanli.silent_signals.sos;

import com.ramilastanli.silent_signals.security.model.CustomUserDetails;
import com.ramilastanli.silent_signals.security.util.SecurityUtils;
import com.ramilastanli.silent_signals.sos.model.SosLog;
import com.ramilastanli.silent_signals.sos.model.dto.SosRequestDto;
import com.ramilastanli.silent_signals.sos.service.SosService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sos")
@RequiredArgsConstructor
@Slf4j
public class SosController {

    private final SosService sosService;

    @PostMapping("/send")
    public ResponseEntity<String> triggerSos(
            @AuthenticationPrincipal CustomUserDetails userDetails,
            @Valid @RequestBody SosRequestDto requestDto) {


        log.info("SOS triggered by UserId: {} ({}) at Lat: {}, Lon: {}",
                userDetails.getId(),
                userDetails.getUsername(),
                requestDto.getLatitude(),
                requestDto.getLongitude());

        sosService.triggerSos(
                userDetails.getId(),
                userDetails.getUsername(),
                requestDto.getLatitude(),
                requestDto.getLongitude(),
                requestDto.getMessage()
        );

        return ResponseEntity.ok("SOS signal has been successfully broadcasted and stored in Redis");
    }

    @PostMapping("/acknowledge/{victimId}")
    public ResponseEntity<String> acknowledgeSos(@PathVariable Long victimId) {
        Long helperId = SecurityUtils.getCurrentUserId();

        sosService.acknowledgeSos(victimId, helperId);

        return ResponseEntity.ok("Kömək bildirişi göndərildi.");
    }

    @GetMapping("/history")
    public ResponseEntity<List<SosLog>> getMySosHistory (@AuthenticationPrincipal CustomUserDetails userDetails) {
        Long userId = userDetails.getId();
        return ResponseEntity.ok().body(sosService.getUserHistory(userId));
    }
}
