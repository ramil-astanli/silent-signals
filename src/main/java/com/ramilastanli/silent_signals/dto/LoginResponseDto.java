package com.ramilastanli.silent_signals.dto;

public record LoginResponseDto(String message, UserDto user, String jwtToken) {
}