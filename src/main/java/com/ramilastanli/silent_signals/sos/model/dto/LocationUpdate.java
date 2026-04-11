package com.ramilastanli.silent_signals.sos.model.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class LocationUpdate {
    private Double latitude;
    private Double longitude;
    private Long victimId;
}