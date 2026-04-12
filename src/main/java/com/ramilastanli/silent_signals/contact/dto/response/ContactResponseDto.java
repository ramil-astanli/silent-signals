package com.ramilastanli.silent_signals.contact.dto.response;

public record ContactResponseDto(
        Long id,
        String name,
        String phoneNumber,
        String email
) {}
