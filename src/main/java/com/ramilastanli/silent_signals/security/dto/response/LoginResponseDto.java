package com.ramilastanli.silent_signals.security.dto.response;

public record LoginResponseDto(String message, UserDto user, String jwtToken) {
}