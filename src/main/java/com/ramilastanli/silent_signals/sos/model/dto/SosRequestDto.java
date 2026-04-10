package com.ramilastanli.silent_signals.sos.model.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class SosRequestDto {

    @NotNull(message = "Latitude can not be null")
    @Min(value = -90, message = "Invalid Latitude")
    @Max(value = 90,message = "Invalid Latitude")
    private Double latitude;

    @NotNull(message = "Longtitude can not be null")
    @Min(value = -180, message = "Invalid longitude")
    @Max(value = 180, message = "Invalid longitude")
    private Double longitude;

    private String message;

}
