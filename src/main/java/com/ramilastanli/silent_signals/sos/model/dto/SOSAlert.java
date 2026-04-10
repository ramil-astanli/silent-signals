package com.ramilastanli.silent_signals.sos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class SOSAlert {
    private String senderName;
    private double latitude;
    private double longitude;
    private String message;
    private Instant timestamp;
}