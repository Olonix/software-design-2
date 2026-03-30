package com.example.rateprovider.web;

import com.example.rateprovider.config.ProviderApplicationProperties;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;


@Component
public class ServerHttpExchangeLogger extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(ServerHttpExchangeLogger.class);

    private final ClientNameResolver clientNameResolver;
    private final String endpointPath;

    public ServerHttpExchangeLogger(ClientNameResolver clientNameResolver,
                                    ProviderApplicationProperties properties) {
        this.clientNameResolver = clientNameResolver;
        this.endpointPath = properties.getEndpointPath();
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !endpointPath.equals(request.getRequestURI());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        ContentCachingRequestWrapper cachedRequest = new ContentCachingRequestWrapper(request);
        ContentCachingResponseWrapper cachedResponse = new ContentCachingResponseWrapper(response);
        logRequest(cachedRequest);
        try {
            filterChain.doFilter(cachedRequest, cachedResponse);
        } finally {
            logResponse(cachedRequest, cachedResponse);
            cachedResponse.copyBodyToResponse();
        }
    }

    private void logRequest(ContentCachingRequestWrapper request) {
        log.info("Server request: method={} path={} client={} query={}",
                request.getMethod(),
                request.getRequestURI(),
                clientNameResolver.resolve(request),
                safeQuery(request));
    }

    private void logResponse(ContentCachingRequestWrapper request, ContentCachingResponseWrapper response) {
        log.info("Server response: method={} path={} status={} body={}",
                request.getMethod(),
                request.getRequestURI(),
                response.getStatus(),
                responseBody(response));
    }

    private String safeQuery(HttpServletRequest request) {
        String query = request.getQueryString();
        if (query == null || query.isBlank()) {
            return "-";
        }
        return query;
    }

    private String responseBody(ContentCachingResponseWrapper response) {
        byte[] content = response.getContentAsByteArray();
        if (content.length == 0) {
            return "-";
        }
        return new String(content, StandardCharsets.UTF_8);
    }
}
