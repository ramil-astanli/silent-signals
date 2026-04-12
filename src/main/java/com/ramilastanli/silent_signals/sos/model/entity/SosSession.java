package com.ramilastanli.silent_signals.sos.model.entity;

import com.ramilastanli.silent_signals.sos.model.SosStatus;
import lombok.*;

import java.io.Serializable;
import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class SosSession implements Serializable {
    private String sosId;
    private Long userId;
    private String userEmail;
    private double latitude;
    private double longitude;
    private String message;
    private Instant createdAt;
    private SosStatus status = SosStatus.ACTIVE;
    private Long acknowledgedBy;
}
