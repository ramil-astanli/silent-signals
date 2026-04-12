package com.ramilastanli.silent_signals.contact.dto.request;

public record ContactRequestDto(
        String name,
        String phoneNumber,
        String email
) {
}
