package com.ramilastanli.silent_signals.sos.model.dto;

import lombok.*;

import java.time.Instant;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApiResponse<T> {

    private String message;
    private boolean success;
    private T data;
    private Instant timeStamp;

    public static <T> ApiResponse<T> success(String message, T data) {
        return  new ApiResponse<>(message,true,data,Instant.now());
    }

    public static <T> ApiResponse<T> error(String message){
        return new ApiResponse<>(message, false, null, Instant.now());
    }

}
