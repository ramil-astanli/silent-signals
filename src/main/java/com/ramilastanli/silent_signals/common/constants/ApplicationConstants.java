package com.ramilastanli.silent_signals.common.constants;

public final class ApplicationConstants {

    private ApplicationConstants() {
        throw new AssertionError("Utility class cannot be instantiated");
    }

    public static final String JWT_SECRET_KEY = "JWT_SECRET";
    public static final String JWT_SECRET_DEFAULT_VALUE = "jxgEQeXHuPq8VdbyYFNkANdudQ53YUn4jxgEQeXHuPq8VdbyYFNkANdudQ53YUn4";
    public static final String JWT_HEADER = "Authorization";

    public static final String ROLE_USER = "ROLE_USER";
    public static final String ROLE_CONTACT = "ROLE_CONTACT";
    public static final String ROLE_ADMIN = "ROLE_ADMIN";

    public static final String SYSTEM = "SYSTEM";
    public static final String SOS_SESSION_PREFIX = "SOS_SESSION:";
}