package org.delcom.jeckspringbootulos.framework.view;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpServletResponseWrapper;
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
        String policy = policyFor(path);
        if (policy == null) {
            chain.doFilter(request, response);
            return;
        }
        response.setHeader(CACHE_CONTROL, policy);
        chain.doFilter(request, new FixedCacheResponse(response));
    }

    private static String policyFor(String path) {
        if (path.startsWith("/VAADIN/build/")) {
            return HASHED_ASSETS;
        }
        if (path.startsWith("/images/") || path.startsWith("/lumo/") || path.equals("/styles.css")) {
            return OTHER_ASSETS;
        }
        return null;
    }

    /** Mengabaikan upaya komponen lain menimpa Cache-Control yang sudah kita tetapkan. */
    private static final class FixedCacheResponse extends HttpServletResponseWrapper {

        FixedCacheResponse(HttpServletResponse response) {
            super(response);
        }

        @Override
        public void setHeader(String name, String value) {
            if (!CACHE_CONTROL.equalsIgnoreCase(name)) {
                super.setHeader(name, value);
            }
        }

        @Override
        public void addHeader(String name, String value) {
            if (!CACHE_CONTROL.equalsIgnoreCase(name)) {
                super.addHeader(name, value);
            }
        }
    }
}