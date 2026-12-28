package com.example.springSecurity1.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import org.springframework.web.util.ContentCachingRequestWrapper;
import org.springframework.web.util.ContentCachingResponseWrapper;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Component
@RequiredArgsConstructor
public class CustomLoggingFilter extends OncePerRequestFilter {

    private static final Logger logger= LoggerFactory.getLogger(CustomLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        // Wrap request and response to read body multiple times
        ContentCachingRequestWrapper requestWrapper = new ContentCachingRequestWrapper(request,-1);
        ContentCachingResponseWrapper responseWrapper = new ContentCachingResponseWrapper(response);

        long startTime = System.currentTimeMillis();

        try {
            filterChain.doFilter(requestWrapper, responseWrapper);
        } finally {
            long duration = System.currentTimeMillis() - startTime;

            // Log request
            logRequest(requestWrapper);

            // Log response
            logResponse(responseWrapper, duration);

            // Ensure response body is written to the client
            responseWrapper.copyBodyToResponse();
        }
    }

    private void logRequest(ContentCachingRequestWrapper request) {
        String body = new String(request.getContentAsByteArray(), StandardCharsets.UTF_8);
        logger.info("=== REQUEST ===");
        logger.info("Method: {}", request.getMethod());
        logger.info("URI: {}", request.getRequestURI());
        logger.info("Query String: {}", request.getQueryString());
        logger.info("Headers: {}", getHeaders(request));
        logger.info("Body: {}", body);
    }

    private void logResponse(ContentCachingResponseWrapper response, long duration) {
        String body = new String(response.getContentAsByteArray(), StandardCharsets.UTF_8);
        logger.info("=== RESPONSE ===");
        logger.info("Status: {}", response.getStatus());
        logger.info("Headers: {}", getHeaders(response));
        logger.info("Body: {}", body);
        logger.info("Duration: {} ms", duration);
    }

    private String getHeaders(HttpServletRequest request) {
        // Simple implementation – you can customise to log only specific headers
        StringBuilder sb = new StringBuilder();
        request.getHeaderNames().asIterator()
                .forEachRemaining(name -> sb.append(name).append(": ")
                        .append(request.getHeader(name)).append("; "));
        return sb.toString();
    }

    private String getHeaders(HttpServletResponse response) {
        // For response headers
        StringBuilder sb = new StringBuilder();
        response.getHeaderNames().forEach(name -> sb.append(name).append(": ")
                .append(response.getHeader(name)).append("; "));
        return sb.toString();
    }
}
