package com.ramilastanli.silent_signals.sos.model;

import com.ramilastanli.silent_signals.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "sos_logs")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SosLog extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long userId;

    @Column(nullable = false)
    private Instant startTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private SosStatus status; // Sənin enumun: ACTIVE, ACKNOWLEDGED, RESOLVED

    // Task 8: Location Retrieval üçün vacibdir
    private Double latitude;
    private Double longitude;

    // Hansı kanallarla bildiriş göndərildiyi (WebSocket, Email və s.)
    private String notificationChannels;
}
