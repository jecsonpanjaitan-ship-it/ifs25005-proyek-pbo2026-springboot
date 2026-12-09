package org.delcom.jeckspringbootulos.framework.view;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

/** Memberi masa simpan cache panjang untuk aset statis agar kunjungan ulang cepat. */
@Component
public class StaticCacheFilter extends OncePerRequestFilter {

    private static final String CACHE_CONTROL = "Cache-Control";
    private static final String HASHED_ASSETS = "public, max-age=31536000, immutable";
    private static final String OTHER_ASSETS = "public, max-age=86400";

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (path.startsWith("/VAADIN/build/")) {
            response.setHeader(CACHE_CONTROL, HASHED_ASSETS);
        } else if (path.startsWith("/images/") || path.startsWith("/lumo/")
                || path.equals("/styles.css")) {
            response.setHeader(CACHE_CONTROL, OTHER_ASSETS);
        }
        chain.doFilter(request, response);
    }
}