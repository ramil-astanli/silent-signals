package com.ramilastanli.silent_signals.sos.model.entity;

import com.ramilastanli.silent_signals.sos.model.SosStatus;
import com.ramilastanli.silent_signals.user.entity.BaseEntity;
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
    private SosStatus status;

    private Double latitude;
    private Double longitude;

    private String notificationChannels;
}
