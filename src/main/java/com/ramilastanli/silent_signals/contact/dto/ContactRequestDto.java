package com.ramilastanli.silent_signals.contact.dto;

public record ContactRequestDto(
        String name,
        String phoneNumber,
        String email
) {
}
