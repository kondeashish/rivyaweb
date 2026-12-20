package com.rivya.web.web.filter;

import com.rivya.web.web.publicsite.SiteRenderController;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import org.springframework.web.filter.OncePerRequestFilter;

/**
 * REPLACES the JHipster-generated SpaWebFilter.
 *
 * Page requests (GET, not an API call or a file) are forwarded to SiteRenderController, which
 * pre-renders public website pages for SEO and serves the plain React shell for CMS pages.
 */
public class SpaWebFilter extends OncePerRequestFilter {

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
        throws ServletException, IOException {
        String path = request.getRequestURI().substring(request.getContextPath().length());
        if (
            "GET".equalsIgnoreCase(request.getMethod()) &&
            !path.startsWith("/api") &&
            !path.startsWith("/management") &&
            !path.startsWith("/v3/api-docs") &&
            !path.startsWith("/h2-console") &&
            !path.startsWith(SiteRenderController.RENDER_PATH) &&
            !path.contains(".") &&
            path.matches("/(.*)")
        ) {
            request.getRequestDispatcher(SiteRenderController.RENDER_PATH).forward(request, response);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
