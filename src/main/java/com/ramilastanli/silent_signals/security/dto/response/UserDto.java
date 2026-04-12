package com.ramilastanli.silent_signals.security.dto.response;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.time.Instant;

@Getter
@Setter
@ToString
public class UserDto {

    private Long userId;
    private String username;
    private String email;
    private String role; // "ROLE_USER" və ya "ROLE_ADMIN"
    private Instant createdAt;

    // Əgər gələcəkdə profil şəkli və ya telefon əlavə etsən:
    // private String phoneNumber;
    // private String profileImageUrl;
}