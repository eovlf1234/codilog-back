package com.codilog.back.config;

import java.time.Duration;

public class TokenExpiration {

    public static final Duration ACCESS_TOKEN = Duration.ofMinutes(15);

    public static final Duration REFRESH_TOKEN = Duration.ofDays(7);
}
