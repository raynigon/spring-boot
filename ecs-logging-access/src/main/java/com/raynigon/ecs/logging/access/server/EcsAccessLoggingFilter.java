package com.raynigon.ecs.logging.access.server;

import ch.qos.logback.access.common.servlet.TeeFilter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.springframework.http.MediaType;

import java.io.IOException;
import java.util.Locale;

/**
 * A {@link TeeFilter} which never captures the body of {@code multipart/form-data} requests.
 *
 * <p>{@code TeeFilter} reads and closes the raw request {@code InputStream} before the
 * servlet container has parsed it. The container's multipart parser needs that same stream
 * afterwards, so every multipart request would fail before it reaches the controller.
 *
 * <p>{@code TeeFilter} always captures request and response together, therefore the response
 * body of a multipart request is not captured either. The access log entry is still written.
 */
public class EcsAccessLoggingFilter extends TeeFilter {

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        if (isMultipart(request)) {
            chain.doFilter(request, response);
        } else {
            super.doFilter(request, response, chain);
        }
    }

    private static boolean isMultipart(ServletRequest request) {
        String contentType = request.getContentType();
        return contentType != null
                && contentType.toLowerCase(Locale.ROOT).startsWith(MediaType.MULTIPART_FORM_DATA_VALUE);
    }
}
