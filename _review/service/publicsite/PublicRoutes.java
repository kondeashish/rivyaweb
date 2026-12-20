package com.rivya.web.service.publicsite;

import java.util.Set;

/**
 * Decides which URLs belong to the public website and which to the JHipster CMS.
 * Keep CMS_SEGMENTS in sync with src/main/webapp/app/public-site/routes-config.ts.
 */
public final class PublicRoutes {

    /** First path segments handled by the JHipster CMS application. */
    public static final Set<String> CMS_SEGMENTS = Set.of(
        "cms",
        "login",
        "logout",
        "account",
        "admin",
        "register",
        "docs",
        "error",
        "accessdenied",
        "site-setting",
        "service-offering",
        "product",
        "product-image",
        "highlight",
        "site-page",
        "media-asset",
        "enquiry"
    );

    private PublicRoutes() {}

    /** Normalises a request path: no trailing slash, always starts with "/". */
    public static String normalise(String path) {
        if (path == null || path.isEmpty()) {
            return "/";
        }
        String p = path.startsWith("/") ? path : "/" + path;
        while (p.length() > 1 && p.endsWith("/")) {
            p = p.substring(0, p.length() - 1);
        }
        return p;
    }

    public static String firstSegment(String path) {
        String p = normalise(path);
        if ("/".equals(p)) {
            return "";
        }
        int next = p.indexOf('/', 1);
        return next < 0 ? p.substring(1) : p.substring(1, next);
    }

    public static boolean isCms(String path) {
        return CMS_SEGMENTS.contains(firstSegment(path));
    }
}
