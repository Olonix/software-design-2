package com.example.rateprovider.web;

import javax.servlet.http.HttpServletRequest;
import java.util.Objects;


public final class ClientNameResolver {

    private final String headerName;

    public ClientNameResolver(String headerName) {
        this.headerName = Objects.requireNonNull(headerName, "headerName");
    }

    public String resolve(HttpServletRequest request) {
        String headerValue = request.getHeader(headerName);
        if (hasText(headerValue)) {
            return headerValue.trim();
        }
        return remoteAddress(request);
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    private String remoteAddress(HttpServletRequest request) {
        String remoteAddress = request.getRemoteAddr();
        if (hasText(remoteAddress)) {
            return remoteAddress;
        }
        return "unknown";
    }
}
