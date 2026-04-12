package com.ramilastanli.silent_signals.common.util;

import com.ramilastanli.silent_signals.common.constants.ApplicationConstants;
import com.ramilastanli.silent_signals.user.entity.User;
import com.ramilastanli.silent_signals.security.model.CustomUserDetails;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public class ApplicationUtility {

    public static String getLoggedInUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null || !authentication.isAuthenticated() ||
                "anonymousUser".equals(authentication.getPrincipal())) {
            return ApplicationConstants.SYSTEM;
        }

        Object principal = authentication.getPrincipal();

        if (principal instanceof CustomUserDetails userDetails) {
            return userDetails.getUsername();
        }

        if (principal instanceof User user) {
            return user.getEmail();
        }

        return principal.toString();
    }
}