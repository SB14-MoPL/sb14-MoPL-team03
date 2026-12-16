package com.sprint.mopl.global.web;

import jakarta.servlet.http.HttpServletRequest;

public final class ClientIpResolver {

    private ClientIpResolver() {}

    public static String resolve(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (hasText(forwardedFor)) {
            int commaIdx = forwardedFor.indexOf(',');
            String first = (commaIdx >= 0 ? forwardedFor.substring(0, commaIdx) : forwardedFor).trim();
            if (hasText(first)) {
                return first;
            }
        }
        String realIp = request.getHeader("X-Real-Ip");
        if (hasText(realIp)) {
            return realIp.trim();
        }
        return request.getRemoteAddr();
    }

    private static boolean hasText(String value) {
        return value != null && !value.isBlank();
    }
}
