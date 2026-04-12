package com.ramilastanli.silent_signals.security.util;

import com.ramilastanli.silent_signals.security.model.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

public final class SecurityUtils {

    private SecurityUtils() {}

    public static Long getCurrentUserId() {

        return Optional.ofNullable(SecurityContextHolder.getContext().getAuthentication())
                .map(Authentication::getPrincipal)
                .filter(principal -> principal instanceof CustomUserDetails)
                .map(principal -> ((CustomUserDetails) principal).getId())
                .orElseThrow(() -> new RuntimeException("Sisteme giris edilmeyib"));
    }
}